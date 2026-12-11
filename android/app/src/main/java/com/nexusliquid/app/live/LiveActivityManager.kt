package com.nexusliquid.app.live

import android.app.PendingIntent
import com.nexusliquid.app.model.ActiveIslandMode
import com.nexusliquid.app.model.AudioActivityState
import com.nexusliquid.app.model.BatteryState
import com.nexusliquid.app.model.DownloadProgressState
import com.nexusliquid.app.model.IncomingCallState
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Koordinator pusat untuk Aktivitas Langsung, Panggilan Masuk, Progress Unduhan,
 * Pop-up Notifikasi, Panel Cepat, dan Tumpukan Dynamic Island yang dapat ditukar.
 */
object LiveActivityManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val _incomingCall = MutableStateFlow(IncomingCallState())
    val incomingCall: StateFlow<IncomingCallState> = _incomingCall.asStateFlow()

    private val _currentNotification = MutableStateFlow<NotificationItem?>(null)
    val currentNotification: StateFlow<NotificationItem?> = _currentNotification.asStateFlow()

    private val _downloadProgress = MutableStateFlow(DownloadProgressState())
    val downloadProgress: StateFlow<DownloadProgressState> = _downloadProgress.asStateFlow()

    private val _notificationHistory = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notificationHistory: StateFlow<List<NotificationItem>> = _notificationHistory.asStateFlow()

    private val _isNotificationCenterOpen = MutableStateFlow(false)
    val isNotificationCenterOpen: StateFlow<Boolean> = _isNotificationCenterOpen.asStateFlow()

    private val _autoPopupVisible = MutableStateFlow(false)
    val autoPopupVisible: StateFlow<Boolean> = _autoPopupVisible.asStateFlow()

    private val _quickPanelActive = MutableStateFlow(false)
    val quickPanelActive: StateFlow<Boolean> = _quickPanelActive.asStateFlow()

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

    private val _selectedStackKey = MutableStateFlow<String?>(null)

    private var notificationExpiryJob: Job? = null
    private var downloadAutoClearJob: Job? = null
    private var timerJob: Job? = null
    private var stopwatchJob: Job? = null
    private var screenRecordJob: Job? = null
    private var batteryBannerJob: Job? = null

    private var onUserDismissSystemNotification: ((String) -> Unit)? = null
    private var onUserClearAllSystemNotifications: ((List<String>) -> Unit)? = null

    val activeStack: StateFlow<List<ActiveIslandMode>> = combine(
        _incomingCall,
        _currentNotification,
        _downloadProgress,
        _screenRecording,
        _timer,
        _stopwatch,
        _mediaState,
        _battery,
        _audioActivity,
        _quickPanelActive,
        _selectedStackKey
    ) { values ->
        val callState = values[0] as IncomingCallState
        val notif = values[1] as NotificationItem?
        val downloadState = values[2] as DownloadProgressState
        val recording = values[3] as ScreenRecordingState
        val timerState = values[4] as TimerState
        val stopwatchState = values[5] as StopwatchState
        val media = values[6] as MediaState
        val batteryState = values[7] as BatteryState
        val audio = values[8] as AudioActivityState
        val quickPanel = values[9] as Boolean
        val preferredKey = values[10] as String?

        val raw = buildList {
            if (callState.isActive) add(ActiveIslandMode.IncomingCall(callState))
            if (notif != null) add(ActiveIslandMode.NotificationAlert(notif))
            if (downloadState.isActive) add(ActiveIslandMode.DownloadProgress(downloadState))
            if (recording.isRecording) add(ActiveIslandMode.ScreenRecording(recording))
            if (timerState.isActive) add(ActiveIslandMode.TimerLive(timerState))
            if (stopwatchState.isActive) add(ActiveIslandMode.StopwatchLive(stopwatchState))
            if (media.isActive) add(ActiveIslandMode.MediaPlayback(media))
            if (batteryState.showBanner) add(ActiveIslandMode.BatteryAlert(batteryState))
            if (audio.isAudioActive && !media.isActive) add(ActiveIslandMode.AudioIndicator(audio))
            if (quickPanel) add(ActiveIslandMode.QuickPanel)
        }

        if (raw.isEmpty()) {
            emptyList()
        } else if (preferredKey != null && raw.any { it.stackKey == preferredKey }) {
            val front = raw.first { it.stackKey == preferredKey }
            val rest = raw.filterNot { it.stackKey == preferredKey }
            listOf(front) + rest
        } else {
            raw
        }
    }.stateIn(scope, SharingStarted.Eagerly, emptyList())

    val activeMode: StateFlow<ActiveIslandMode> = activeStack
        .map { it.firstOrNull() ?: ActiveIslandMode.Idle }
        .stateIn(scope, SharingStarted.Eagerly, ActiveIslandMode.Idle)

    val stackedBackModes: StateFlow<List<ActiveIslandMode>> = activeStack
        .map { if (it.size > 1) it.drop(1) else emptyList() }
        .stateIn(scope, SharingStarted.Eagerly, emptyList())

    fun swapToNextActivity() {
        val stack = activeStack.value
        if (stack.size < 2) return
        _selectedStackKey.value = stack[1].stackKey
    }

    fun selectActivityByKey(stackKey: String) {
        val stack = activeStack.value
        if (stack.any { it.stackKey == stackKey }) {
            _selectedStackKey.value = stackKey
        }
    }

    fun openQuickPanelMode() {
        _quickPanelActive.value = true
        _selectedStackKey.value = ActiveIslandMode.QuickPanel.stackKey
    }

    fun closeQuickPanelMode() {
        _quickPanelActive.value = false
        if (_selectedStackKey.value == ActiveIslandMode.QuickPanel.stackKey) {
            _selectedStackKey.value = null
        }
    }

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

    fun updateIncomingCall(state: IncomingCallState) {
        _incomingCall.value = state
        if (state.isActive) {
            _selectedStackKey.value = "call:${state.key}"
            _autoPopupVisible.value = true
        } else if (_selectedStackKey.value?.startsWith("call:") == true) {
            _autoPopupVisible.value = false
            _selectedStackKey.value = null
        }
    }

    fun clearIncomingCallByKey(key: String) {
        if (_incomingCall.value.isActive && _incomingCall.value.key == key) {
            updateIncomingCall(IncomingCallState(isActive = false))
        }
    }

    fun updateDownloadProgress(state: DownloadProgressState) {
        downloadAutoClearJob?.cancel()
        _downloadProgress.value = state
        if (state.isActive && _incomingCall.value.isActive.not() && _currentNotification.value == null) {
            _selectedStackKey.value = "download:${state.key}"
        }
        if (state.isActive && state.progressPercent >= 100) {
            downloadAutoClearJob = scope.launch {
                delay(2800L)
                if (_downloadProgress.value.key == state.key) {
                    clearDownloadProgressByKey(state.key)
                }
            }
        }
    }

    fun clearDownloadProgressByKey(key: String) {
        if (_downloadProgress.value.isActive && _downloadProgress.value.key == key) {
            _downloadProgress.value = DownloadProgressState(isActive = false)
            if (_selectedStackKey.value == "download:$key") {
                _selectedStackKey.value = null
            }
        }
    }

    fun postNotification(
        item: NotificationItem,
        autoDismissSeconds: Float,
        showPopup: Boolean = true,
        autoExpandPopup: Boolean = true
    ) {
        upsertNotificationInCenter(item)
        if (!showPopup) return

        notificationExpiryJob?.cancel()
        _currentNotification.value = item
        _selectedStackKey.value = "notif:${item.key}"
        _autoPopupVisible.value = autoExpandPopup
        notificationExpiryJob = scope.launch {
            delay((autoDismissSeconds * 1000L).toLong().coerceAtLeast(2200L))
            _autoPopupVisible.value = false
            _currentNotification.value = null
            if (_selectedStackKey.value == "notif:${item.key}") {
                _selectedStackKey.value = null
            }
        }
    }

    fun upsertNotificationInCenter(item: NotificationItem) {
        val current = _notificationHistory.value.filterNot { it.key == item.key }
        _notificationHistory.value = (listOf(item) + current)
            .sortedByDescending { it.timestampMs }
            .take(60)
    }

    fun removeNotificationByKey(key: String) {
        _notificationHistory.value = _notificationHistory.value.filterNot { it.key == key }
        clearIncomingCallByKey(key)
        clearDownloadProgressByKey(key)
        if (_currentNotification.value?.key == key) {
            notificationExpiryJob?.cancel()
            _autoPopupVisible.value = false
            _currentNotification.value = null
            if (_selectedStackKey.value == "notif:$key") {
                _selectedStackKey.value = null
            }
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
            _autoPopupVisible.value = false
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

    fun dismissCurrentPopupOnly() {
        notificationExpiryJob?.cancel()
        _autoPopupVisible.value = false
        val currentKey = _currentNotification.value?.key
        _currentNotification.value = null
        if (currentKey != null && _selectedStackKey.value == "notif:$currentKey") {
            _selectedStackKey.value = null
        }
    }

    fun collapseAutoPopup() {
        _autoPopupVisible.value = false
    }

    fun updateMediaState(state: MediaState) {
        _mediaState.value = state
    }

    fun updateScreenRecording(isRecording: Boolean, canStop: Boolean = false, stopIntent: PendingIntent? = null) {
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
            _selectedStackKey.value = "recording"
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
            if (_selectedStackKey.value == "recording") {
                _selectedStackKey.value = null
            }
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
        _selectedStackKey.value = "timer"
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
        if (_selectedStackKey.value == "timer") {
            _selectedStackKey.value = null
        }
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
        _selectedStackKey.value = "stopwatch"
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
        if (_selectedStackKey.value == "stopwatch") {
            _selectedStackKey.value = null
        }
    }

    fun updateBattery(levelPercent: Int, isCharging: Boolean, triggerBanner: Boolean) {
        _battery.value = BatteryState(
            levelPercent = levelPercent,
            isCharging = isCharging,
            showBanner = triggerBanner
        )
        if (triggerBanner) {
            batteryBannerJob?.cancel()
            batteryBannerJob = scope.launch {
                delay(4600L)
                _battery.value = _battery.value.copy(showBanner = false)
            }
        }
    }

    fun updateAudioActivity(isActive: Boolean, label: String = "Audio Aktif") {
        _audioActivity.value = AudioActivityState(isAudioActive = isActive, modeLabel = label)
    }
}
