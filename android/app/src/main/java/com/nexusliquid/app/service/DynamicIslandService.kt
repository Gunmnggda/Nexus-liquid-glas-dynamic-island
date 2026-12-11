package com.nexusliquid.app.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.BatteryManager
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.nexusliquid.app.MainActivity
import com.nexusliquid.app.NexusLiquidApp
import com.nexusliquid.app.R
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.overlay.OverlayManager
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.tools.QuickToolsManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class DynamicIslandService : Service() {

    companion object {
        const val ACTION_START = "com.nexusliquid.app.action.START"
        const val ACTION_STOP = "com.nexusliquid.app.action.STOP"
        private const val FGS_NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, DynamicIslandService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, DynamicIslandService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var settingsManager: SettingsManager
    private lateinit var mediaSessionManager: MediaSessionManager
    private lateinit var overlayManager: OverlayManager
    private var audioManager: AudioManager? = null
    private var lastChargingState: Boolean? = null
    private var didDisableSystemHeadsUp = false

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            intent ?: return
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            if (level < 0 || scale <= 0) return

            val pct = (level * 100) / scale
            val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL

            val changed = lastChargingState != null && lastChargingState != isCharging && isCharging
            lastChargingState = isCharging
            LiveActivityManager.updateBattery(
                levelPercent = pct,
                isCharging = isCharging,
                triggerBanner = changed
            )
        }
    }

    private val audioPlaybackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: MutableList<AudioPlaybackConfiguration>?) {
            val active = !configs.isNullOrEmpty()
            LiveActivityManager.updateAudioActivity(
                isActive = active,
                label = if (active) "Output Audio Aktif" else "Siaga"
            )
        }
    }

    override fun onCreate() {
        super.onCreate()
        settingsManager = SettingsManager(applicationContext)
        mediaSessionManager = MediaSessionManager(applicationContext)
        overlayManager = OverlayManager(
            context = applicationContext,
            settingsManager = settingsManager,
            mediaSessionManager = mediaSessionManager
        )
        audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager

        promoteToForeground()

        if (PermissionManager.snapshot(this).overlayGranted) {
            overlayManager.attach()
        } else {
            stopSelf()
            return
        }

        QuickToolsManager.startMonitoring(applicationContext)
        mediaSessionManager.startListening()
        ContextCompat.registerReceiver(
            this,
            batteryReceiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        audioManager?.registerAudioPlaybackCallback(audioPlaybackCallback, null)

        serviceScope.launch {
            mediaSessionManager.mediaState.collectLatest { media ->
                LiveActivityManager.updateMediaState(media)
            }
        }

        serviceScope.launch {
            settingsManager.settingsFlow.collectLatest { settings ->
                if (!settings.isServiceEnabled) {
                    restoreSystemHeadsUpIfNeeded()
                    stopSelf()
                } else if (!PermissionManager.snapshot(this@DynamicIslandService).overlayGranted) {
                    settingsManager.update { it.copy(isServiceEnabled = false) }
                    restoreSystemHeadsUpIfNeeded()
                    stopSelf()
                } else {
                    syncSystemHeadsUpSuppression(settings.suppressSystemHeadsUp)
                }
            }
        }
    }

    private fun syncSystemHeadsUpSuppression(shouldSuppress: Boolean) {
        val perms = PermissionManager.snapshot(this)
        if (!perms.writeSecureSettingsGranted) return

        if (shouldSuppress && perms.systemHeadsUpEnabled) {
            if (PermissionManager.setSystemHeadsUpEnabled(this, false)) {
                didDisableSystemHeadsUp = true
            }
        } else if (!shouldSuppress && didDisableSystemHeadsUp) {
            PermissionManager.setSystemHeadsUpEnabled(this, true)
            didDisableSystemHeadsUp = false
        }
    }

    private fun restoreSystemHeadsUpIfNeeded() {
        if (didDisableSystemHeadsUp) {
            PermissionManager.setSystemHeadsUpEnabled(this, true)
            didDisableSystemHeadsUp = false
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            restoreSystemHeadsUpIfNeeded()
            stopSelf()
            return START_NOT_STICKY
        }
        serviceScope.launch {
            val current = settingsManager.settingsFlow.first()
            if (current.isServiceEnabled) {
                syncSystemHeadsUpSuppression(current.suppressSystemHeadsUp)
            }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        overlayManager.onConfigurationChanged()
    }

    private fun promoteToForeground() {
        val openDashboardIntent = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification: Notification = NotificationCompat.Builder(this, NexusLiquidApp.CHANNEL_ISLAND_SERVICE)
            .setSmallIcon(R.drawable.ic_nexus_notification)
            .setContentTitle(getString(R.string.fgs_notification_title))
            .setContentText(getString(R.string.fgs_notification_text))
            .setContentIntent(openDashboardIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                FGS_NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK
            )
        } else {
            startForeground(FGS_NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        restoreSystemHeadsUpIfNeeded()
        runCatching { unregisterReceiver(batteryReceiver) }
        runCatching { audioManager?.unregisterAudioPlaybackCallback(audioPlaybackCallback) }
        mediaSessionManager.stopListening()
        overlayManager.detach()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
