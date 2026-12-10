package com.nexusliquid.app.live

import com.nexusliquid.app.model.ActiveIslandMode
import com.nexusliquid.app.model.AudioActivityState
import com.nexusliquid.app.model.BatteryState
import com.nexusliquid.app.model.MediaState
import com.nexusliquid.app.model.NotificationItem
import com.nexusliquid.app.model.ScreenRecordingState
import com.nexusliquid.app.model.StopwatchState
import com.nexusliquid.app.model.TimerState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Central coordinator for Live Activities, Pop-Up Alerts, and the non-destructive
 * Liquid Glass Notification Center.
 *
 * Original notifications remain in Samsung's Notification Panel unless the user
 * explicitly triggers an individual dismiss or clear action inside the Notification Center.
 */
object LiveActivityManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _currentNotification = MutableStateFlow<NotificationItem?>(null)
    val currentNotification: StateFlow<NotificationItem?> = _currentNotification.asStateFlow()

    private val _notificationHistory = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notificationHistory: StateFlow<List<NotificationItem>> = _notificationHistory.asStateFlow()

    private val _isNotificationCenterOpen = MutableStateFlow(false)
    val isNotificationCenterOpen: StateFlow<Boolean> = _isNotificationCenterOpen.asStateFlow()

    private val _mediaState = MutableStateFlow(MediaState())
    val mediaState: StateFlow<MediaState> = _mediaState.asStateFlow()

    private val _screenRecording = MutableStateFlow(ScreenRecordingState())
    val screenRecording: StateFlow<ScreenRecordingState> = _screenRecording.asStateFlow()

    private val _timer = MutableStateFlow(TimerState())
    val timer: StateFlow<TimerState> = _timer.asStateFlow()

    private val _stopwatch = MutableStateFlow(StopwatchState())
    val stopwatch: StateFlow<StopwatchState> = _stopwatch.asStateFlow()

    private val _battery = MutableStateFlow(BatteryState())
    val battery: StateFlow<BatteryState> = _battery.asStateFlow()

    private val _audioActivity = MutableStateFlow(AudioActivityState())
    val audioActivity: StateFlow<AudioActivityState> = _audioActivity.asStateFlow()

    private var notificationExpiryJob: Job? = null
    private var timerJob: Job? = null
    private var stopwatchJob: Job? = null
    private var screenRecordJob: Job? = null
    private var batteryBannerJob: Job? = null

    private var onUserDismissSystemNotification: ((String) -> Unit)? = null
    private var onUserClearAllSystemNotifications: ((List<String>) -> Unit)? = null

    val activeMode: StateFlow<ActiveIslandMode> = combine(
        _currentNotification,
        _screenRecording,
        _timer,
        _stopwatch,
        _mediaState,
        _battery,
        _audioActivity
    ) { values ->
        val notif = values[0] as NotificationItem?
        val recording = values[1] as ScreenRecordingState
        val timerState = values[2] as TimerState
        val stopwatchState = values[3] as StopwatchState
        val media = values[4] as MediaState
        val batteryState = values[5] as BatteryState
        val audio = values[6] as AudioActivityState

        when {
            notif != null -> ActiveIslandMode.NotificationAlert(notif)
            recording.isRecording -> ActiveIslandMode.ScreenRecording(recording)
            timerState.isActive -> ActiveIslandMode.TimerLive(timerState)
            stopwatchState.isActive -> ActiveIslandMode.StopwatchLive(stopwatchState)
            media.isActive -> ActiveIslandMode.MediaPlayback(media)
            batteryState.showBannerUntilMs > System.currentTimeMillis() -> ActiveIslandMode.BatteryAlert(batteryState)
            audio.isAudioActive -> ActiveIslandMode.AudioIndicator(audio)
            else -> ActiveIslandMode.Idle
        }
    }.stateIn(scope, SharingStarted.Eagerly, ActiveIslandMode.Idle)

    fun bindNotificationCallbacks(
        onDismissSingle: (String) -> Unit,
        onClearAll: (List<String>) -> Unit
    ) {
        onUserDismissSystemNotification = onDismissSingle
        onUserClearAllSystemNotifications = onClearAll
    }

    fun unbindNotificationCallbacks() {
        onUserDismissSystemNotification = null
        onUserClearAllSystemNotifications = null
    }

    fun postNotification(item: NotificationItem, autoDismissSeconds: Float, showPopup: Boolean = true) {
        upsertNotificationInCenter(item)
        if (!showPopup) return

        notificationExpiryJob?.cancel()
        _currentNotification.value = item
        notificationExpiryJob = scope.launch {
            delay((autoDismissSeconds * 1000L).toLong().coerceAtLeast(1800L))
            _currentNotification.value = null
        }
    }

    fun upsertNotificationInCenter(item: NotificationItem) {
        val current = _notificationHistory.value.filterNot { it.key == item.key }
        _notificationHistory.value = (listOf(item) + current)
            .sortedByDescending { it.timestampMs }
            .take(50)
    }

    fun removeNotificationByKey(key: String) {
        _notificationHistory.value = _notificationHistory.value.filterNot { it.key == key }
        if (_currentNotification.value?.key == key) {
            notificationExpiryJob?.cancel()
            _currentNotification.value = null
        }
    }

    fun userDismissFromNotificationCenter(key: String) {
        val target = _notificationHistory.value.firstOrNull { it.key == key } ?: return
        if (!target.isClearable) return
        removeNotificationByKey(key)
        onUserDismissSystemNotification?.invoke(key)
    }

    fun userClearAllDismissible() {
        val clearableKeys = _notificationHistory.value
            .filter { it.isClearable }
            .map { it.key }
        if (clearableKeys.isEmpty()) return

        _notificationHistory.value = _notificationHistory.value.filterNot { it.isClearable }
        if (_currentNotification.value?.isClearable == true) {
            notificationExpiryJob?.cancel()
            _currentNotification.value = null
        }
        onUserClearAllSystemNotifications?.invoke(clearableKeys)
    }

    fun openNotificationCenter() {
        _isNotificationCenterOpen.value = true
    }

    fun closeNotificationCenter() {
        _isNotificationCenterOpen.value = false
    }

    fun toggleNotificationCenter() {
        _isNotificationCenterOpen.value = !_isNotificationCenterOpen.value
    }

    fun dismissCurrentPopupOnly() {
        // Hides the floating pop-up banner while keeping the notification safe in Samsung's shade & Liquid Glass Notification Center
        notificationExpiryJob?.cancel()
        _currentNotification.value = null
    }

    fun updateMediaState(state: MediaState) {
        _mediaState.value = state
    }

    fun updateScreenRecording(isRecording: Boolean, canStop: Boolean = false, stopIntent: android.app.PendingIntent? = null) {
        if (isRecording) {
            if (_screenRecording.value.isRecording) return
            val startedAt = System.currentTimeMillis()
            _screenRecording.value = ScreenRecordingState(
                isRecording = true,
                startedAtMs = startedAt,
                elapsedSeconds = 0L,
                canStopProgrammatically = canStop,
                stopIntent = stopIntent
            )
            screenRecordJob?.cancel()
            screenRecordJob = scope.launch {
                while (isActive) {
                    delay(1000L)
                    val elapsed = (System.currentTimeMillis() - startedAt) / 1000L
                    _screenRecording.value = _screenRecording.value.copy(elapsedSeconds = elapsed)
                }
            }
        } else {
            screenRecordJob?.cancel()
            _screenRecording.value = ScreenRecordingState(isRecording = false)
        }
    }

    fun startTimer(totalSeconds: Long, label: String = "Timer") {
        timerJob?.cancel()
        _timer.value = TimerState(
            isActive = true,
            isPaused = false,
            isFinished = false,
            label = label,
            totalSeconds = totalSeconds,
            remainingSeconds = totalSeconds
        )
        runTimerLoop()
    }

    fun toggleTimerPause() {
        val current = _timer.value
        if (!current.isActive || current.isFinished) return
        if (current.isPaused) {
            _timer.value = current.copy(isPaused = false)
            runTimerLoop()
        } else {
            timerJob?.cancel()
            _timer.value = current.copy(isPaused = true)
        }
    }

    fun stopTimer() {
        timerJob?.cancel()
        _timer.value = TimerState(isActive = false)
    }

    private fun runTimerLoop() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive) {
                delay(1000L)
                val current = _timer.value
                if (!current.isActive || current.isPaused) break
                val next = (current.remainingSeconds - 1L).coerceAtLeast(0L)
                _timer.value = current.copy(
                    remainingSeconds = next,
                    isFinished = next == 0L
                )
                if (next == 0L) break
            }
        }
    }

    fun startOrResumeStopwatch() {
        stopwatchJob?.cancel()
        val baseElapsed = _stopwatch.value.elapsedMillis
        val startWall = System.currentTimeMillis()
        _stopwatch.value = StopwatchState(
            isActive = true,
            isRunning = true,
            elapsedMillis = baseElapsed
        )
        stopwatchJob = scope.launch {
            while (isActive) {
                delay(100L)
                _stopwatch.value = _stopwatch.value.copy(
                    elapsedMillis = baseElapsed + (System.currentTimeMillis() - startWall)
                )
            }
        }
    }

    fun pauseStopwatch() {
        stopwatchJob?.cancel()
        _stopwatch.value = _stopwatch.value.copy(isRunning = false)
    }

    fun resetStopwatch() {
        stopwatchJob?.cancel()
        _stopwatch.value = StopwatchState(isActive = false, isRunning = false, elapsedMillis = 0L)
    }

    fun updateBattery(levelPercent: Int, isCharging: Boolean, triggerBanner: Boolean) {
        val bannerUntil = if (triggerBanner) System.currentTimeMillis() + 4500L else 0L
        _battery.value = BatteryState(
            levelPercent = levelPercent,
            isCharging = isCharging,
            showBannerUntilMs = bannerUntil
        )
        if (triggerBanner) {
            batteryBannerJob?.cancel()
            batteryBannerJob = scope.launch {
                delay(4600L)
                _battery.value = _battery.value.copy(showBannerUntilMs = 0L)
            }
        }
    }

    fun updateAudioActivity(isActive: Boolean, label: String = "Audio Active") {
        _audioActivity.value = AudioActivityState(isAudioActive = isActive, modeLabel = label)
    }
}
