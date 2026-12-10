package com.nexusliquid.app.media

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager as AndroidMediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import com.nexusliquid.app.model.MediaState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MediaSessionManager(private val context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val systemMediaSessionManager =
        context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? AndroidMediaSessionManager
    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val _mediaState = MutableStateFlow(MediaState())
    val mediaState: StateFlow<MediaState> = _mediaState.asStateFlow()

    private var activeController: MediaController? = null
    private var progressJob: Job? = null
    private var isListening = false

    private val listenerComponent by lazy {
        ComponentName(context.packageName, "com.nexusliquid.app.service.NexusNotificationListener")
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            syncFromController(activeController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            syncFromController(activeController)
        }

        override fun onSessionDestroyed() {
            activeController = null
            _mediaState.value = MediaState(isActive = false)
            stopProgressTicker()
        }
    }

    private val sessionsChangedListener =
        AndroidMediaSessionManager.OnActiveSessionsChangedListener { controllers ->
            selectPrimaryController(controllers)
        }

    fun startListening() {
        if (isListening) return
        val manager = systemMediaSessionManager ?: return
        runCatching {
            val initial = manager.getActiveSessions(listenerComponent)
            selectPrimaryController(initial)
            manager.addOnActiveSessionsChangedListener(sessionsChangedListener, listenerComponent)
            isListening = true
        }
    }

    fun stopListening() {
        if (!isListening) return
        runCatching {
            systemMediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsChangedListener)
        }
        activeController?.unregisterCallback(controllerCallback)
        activeController = null
        stopProgressTicker()
        isListening = false
    }

    fun refresh() {
        val manager = systemMediaSessionManager ?: return
        runCatching {
            val sessions = manager.getActiveSessions(listenerComponent)
            selectPrimaryController(sessions)
        }
    }

    fun togglePlayPause() {
        val controller = activeController ?: return
        val isPlaying = controller.playbackState?.state == PlaybackState.STATE_PLAYING
        if (isPlaying) {
            controller.transportControls.pause()
        } else {
            controller.transportControls.play()
        }
    }

    fun skipNext() {
        activeController?.transportControls?.skipToNext()
    }

    fun skipPrevious() {
        activeController?.transportControls?.skipToPrevious()
    }

    fun seekTo(positionMs: Long) {
        activeController?.transportControls?.seekTo(positionMs)
    }

    fun launchPlayerApp() {
        val pkg = _mediaState.value.packageName
        if (pkg.isBlank()) return
        val launchIntent = context.packageManager.getLaunchIntentForPackage(pkg)
            ?.addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
        if (launchIntent != null) {
            runCatching { context.startActivity(launchIntent) }
        }
    }

    private fun selectPrimaryController(controllers: List<MediaController>?) {
        val chosen = controllers?.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: controllers?.firstOrNull()

        if (activeController?.sessionToken != chosen?.sessionToken) {
            activeController?.unregisterCallback(controllerCallback)
            activeController = chosen
            activeController?.registerCallback(controllerCallback)
        }
        syncFromController(activeController)
    }

    private fun syncFromController(controller: MediaController?) {
        if (controller == null) {
            _mediaState.value = MediaState(isActive = false)
            stopProgressTicker()
            return
        }

        val metadata = controller.metadata
        val playback = controller.playbackState
        val stateCode = playback?.state ?: PlaybackState.STATE_NONE
        val isPlaying = stateCode == PlaybackState.STATE_PLAYING
        val isActive = stateCode == PlaybackState.STATE_PLAYING ||
            stateCode == PlaybackState.STATE_PAUSED ||
            stateCode == PlaybackState.STATE_BUFFERING

        if (!isActive || metadata == null) {
            _mediaState.value = MediaState(isActive = false)
            stopProgressTicker()
            return
        }

        val title = metadata.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "Unknown Track"
        val artist = metadata.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: metadata.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: resolveAppLabel(controller.packageName)
        val art = metadata.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: metadata.getBitmap(MediaMetadata.METADATA_KEY_ART)
        val duration = metadata.getLong(MediaMetadata.METADATA_KEY_DURATION).coerceAtLeast(0L)
        val position = playback?.position?.coerceAtLeast(0L) ?: 0L

        _mediaState.value = MediaState(
            isActive = true,
            isPlaying = isPlaying,
            packageName = controller.packageName,
            appName = resolveAppLabel(controller.packageName),
            title = title,
            artist = artist,
            albumArt = art,
            durationMs = duration,
            positionMs = position,
            audioOutputDevice = detectAudioOutputDevice(),
            accentColorHex = resolvePlayerAccent(controller.packageName)
        )

        if (isPlaying) startProgressTicker() else stopProgressTicker()
    }

    private fun startProgressTicker() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (isActive) {
                delay(1000L)
                val current = _mediaState.value
                if (!current.isPlaying) break
                val playbackPos = activeController?.playbackState?.position ?: current.positionMs
                val nextPos = if (current.durationMs > 0) {
                    (current.positionMs + 1000L).coerceAtMost(current.durationMs)
                } else {
                    playbackPos + 1000L
                }
                _mediaState.value = current.copy(
                    positionMs = nextPos,
                    audioOutputDevice = detectAudioOutputDevice()
                )
            }
        }
    }

    private fun stopProgressTicker() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun resolveAppLabel(packageName: String): String {
        return runCatching {
            val appInfo = context.packageManager.getApplicationInfo(packageName, 0)
            context.packageManager.getApplicationLabel(appInfo).toString()
        }.getOrDefault(packageName)
    }

    private fun resolvePlayerAccent(packageName: String): Long {
        return when {
            packageName.contains("spotify", ignoreCase = true) -> 0xFF1DB954L
            packageName.contains("youtube", ignoreCase = true) -> 0xFFFF0033L
            packageName.contains("apple", ignoreCase = true) -> 0xFFFA243CL
            packageName.contains("samsung", ignoreCase = true) -> 0xFF38BDF8L
            else -> 0xFF38BDF8L
        }
    }

    private fun detectAudioOutputDevice(): String {
        val manager = audioManager ?: return "Phone Speaker"
        val devices = manager.getDevices(AudioManager.GET_DEVICES_OUTPUTS)
        val bluetooth = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_BLUETOOTH_A2DP ||
                (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && it.type == AudioDeviceInfo.TYPE_BLE_HEADSET)
        }
        if (bluetooth != null) {
            return bluetooth.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Bluetooth Audio"
        }
        val wired = devices.firstOrNull {
            it.type == AudioDeviceInfo.TYPE_WIRED_HEADSET ||
                it.type == AudioDeviceInfo.TYPE_WIRED_HEADPHONES ||
                it.type == AudioDeviceInfo.TYPE_USB_HEADSET
        }
        if (wired != null) {
            return wired.productName?.toString()?.takeIf { it.isNotBlank() } ?: "Wired Headset"
        }
        return "Galaxy Speaker"
    }
}
