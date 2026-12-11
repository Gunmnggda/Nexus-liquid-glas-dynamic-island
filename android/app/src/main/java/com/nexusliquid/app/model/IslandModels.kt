package com.nexusliquid.app.model

import android.app.PendingIntent
import android.graphics.Bitmap

enum class DesignPreset(val displayName: String, val subtitle: String) {
    IOS_INSPIRED("Gaya iOS", "Kaca obsidian gelap dengan kilau tepi tajam"),
    ULTRA_MINIMAL("Ultra Minimal", "Kapsul kaca tipis yang menyatu dengan kamera layar"),
    PREMIUM_FROSTED("Obsidian Neon", "Kaca obsidian pekat dengan pendar ungu neon & kilau kristal"),
    NEON_GLASS("Kaca Neon", "Tepi prisma bercahaya tinggi dengan pendar atmosferik")
}

enum class GlassThemeMode(val displayName: String, val subtitle: String) {
    PURE_LIQUID_GLASS("Kaca Cair Murni", "Kaca obsidian gelap dengan kilau es kristal"),
    PURPLE_GLASS("Obsidian Ungu", "Kedalaman obsidian pekat dengan pendar ungu neon khas NEXUS"),
    PINK_GLASS("Kaca Merah Muda", "Kaca kuarsa mawar dengan tepi magenta bercahaya"),
    BLUE_GLASS("Kaca Biru", "Kedalaman safir biru dengan pendar elektrik lembut"),
    CRYSTAL_GLASS("Kaca Kristal", "Kejernihan berlian tinggi dengan pantulan prismatik")
}

enum class NotificationPriorityFilter(val displayName: String) {
    ALL("Semua Notifikasi"),
    HIGH_AND_DEFAULT("Prioritas Normal & Tinggi"),
    IMPORTANT_ONLY("Hanya Penting / Mendesak")
}

enum class NotificationAnimStyle(val displayName: String) {
    SPRING_MORPH("Morfing Pegas"),
    FADE_SLIDE("Geser & Pudar"),
    GLOW_PULSE("Denyut Cahaya")
}

enum class ExpandAnimationStyle(val displayName: String) {
    SPRING("Fisika Pegas"),
    SMOOTH_EASE("Halus Alami"),
    SNAPPY("Cepat & Responsif")
}

data class IslandSettings(
    val isServiceEnabled: Boolean = false,
    val autoStartOnBoot: Boolean = true,
    val designPreset: DesignPreset = DesignPreset.PREMIUM_FROSTED,
    val glassTheme: GlassThemeMode = GlassThemeMode.PURPLE_GLASS,

    // A. Ukuran & Bentuk
    val capsuleWidthDp: Float = 208f,
    val capsuleHeightDp: Float = 36f,
    val expandedWidthDp: Float = 358f,
    val expandedHeightDp: Float = 160f,
    val cornerRadiusDp: Float = 24f,

    // B. Posisi & Kamera Samsung Cutout
    val offsetXdp: Float = 0f,
    val offsetYdp: Float = 6f,
    val statusBarMarginDp: Float = 4f,
    val punchHoleOffsetDp: Float = 0f,
    val avoidCenterCameraCutout: Boolean = true,
    val cameraCutoutWidthDp: Float = 32f,

    // C. Transparansi, Opasitas & Border
    val backgroundAlpha: Float = 0.90f,
    val transparency: Float = 0.94f,
    val borderAlpha: Float = 0.68f,
    val borderIntensity: Float = 0.92f,
    val glassStrength: Float = 0.88f,

    // D. Blur & Kaca Buram
    val blurIntensityDp: Float = 20f,
    val frostedStrength: Float = 0.72f,
    val miniBlurDp: Float = 16f,
    val expandedBlurDp: Float = 24f,

    // E. Warna & Glow (Obsidian Neon Violet default)
    val backgroundColorHex: Long = 0xFF080612L,
    val borderColorHex: Long = 0xFFC084FCL,
    val glowColorHex: Long = 0xFFA855F7L,
    val glowIntensity: Float = 0.86f,
    val adaptiveGlowFromApp: Boolean = true,

    // F. Animasi
    val animationSpeedMultiplier: Float = 1.0f,
    val springDamping: Float = 0.76f,
    val fadeDurationMs: Int = 180,
    val expandStyle: ExpandAnimationStyle = ExpandAnimationStyle.SPRING,
    val collapseSpeedMultiplier: Float = 1.0f,
    val animationIntensity: Float = 1.0f,
    val notificationAnimStyle: NotificationAnimStyle = NotificationAnimStyle.SPRING_MORPH,

    // Notifikasi, Blokir Pop-up Bawaan & Privasi
    val notificationDurationSec: Float = 5.0f,
    val hideNotificationContent: Boolean = false,
    val iconOnlyMode: Boolean = false,
    val showNotificationPreview: Boolean = true,
    val autoExpandNotificationPopup: Boolean = true,
    val suppressSystemHeadsUp: Boolean = true,
    val instantReplaceHeadsUpWithoutAdb: Boolean = true,
    val priorityFilter: NotificationPriorityFilter = NotificationPriorityFilter.ALL,
    val enabledAppPackages: Set<String> = DEFAULT_ENABLED_PACKAGES,

    // Flag Preset Kustom Tersimpan
    val hasSavedCustomPreset: Boolean = false
) {
    companion object {
        val DEFAULT_ENABLED_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.instagram.android",
            "org.telegram.messenger",
            "org.telegram.messenger.web",
            "org.thunderdog.challegram",
            "tw.nekomimi.nekogram",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.google.android.gm",
            "com.samsung.android.messaging",
            "com.google.android.apps.messaging",
            "com.discord",
            "jp.naver.line.android",
            "com.twitter.android"
        )
    }
}

data class NotificationActionItem(
    val title: String,
    val actionIntent: PendingIntent?
)

data class NotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val senderName: String,
    val messageBody: String,
    val timestampMs: Long,
    val accentColorHex: Long,
    val appIconBitmap: Bitmap? = null,
    val senderAvatarBitmap: Bitmap? = null,
    val contentIntent: PendingIntent? = null,
    val actions: List<NotificationActionItem> = emptyList(),
    val importance: Int = 3,
    val isClearable: Boolean = true,
    val isSensitive: Boolean = false
)

data class IncomingCallState(
    val key: String = "",
    val isActive: Boolean = false,
    val callerName: String = "",
    val appName: String = "",
    val appIconBitmap: Bitmap? = null,
    val answerIntent: PendingIntent? = null,
    val declineIntent: PendingIntent? = null,
    val contentIntent: PendingIntent? = null
)

data class DownloadProgressState(
    val key: String = "",
    val isActive: Boolean = false,
    val title: String = "Mengunduh...",
    val progressPercent: Int = 0,
    val detailText: String = "",
    val appIconBitmap: Bitmap? = null,
    val cancelIntent: PendingIntent? = null,
    val contentIntent: PendingIntent? = null
)

data class DeviceMonitorSnapshot(
    val ramUsedPercent: Int = 0,
    val ramUsedMb: Long = 0L,
    val ramTotalMb: Long = 0L,
    val batteryPercent: Int = 0,
    val batteryTempC: Float = 0f,
    val isCharging: Boolean = false,
    val networkLabel: String = "Online"
)

data class MediaState(
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val packageName: String = "",
    val appName: String = "",
    val title: String = "",
    val artist: String = "",
    val albumArt: Bitmap? = null,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val audioOutputDevice: String = "Speaker Ponsel",
    val accentColorHex: Long = 0xFFA855F7
)

data class ScreenRecordingState(
    val isRecording: Boolean = false,
    val startedAtMs: Long = 0L,
    val elapsedSeconds: Long = 0L,
    val canStopProgrammatically: Boolean = false,
    val stopIntent: PendingIntent? = null
)

data class TimerState(
    val isActive: Boolean = false,
    val isPaused: Boolean = false,
    val isFinished: Boolean = false,
    val label: String = "Timer",
    val totalSeconds: Long = 300L,
    val remainingSeconds: Long = 300L
)

data class StopwatchState(
    val isActive: Boolean = false,
    val isRunning: Boolean = false,
    val elapsedMillis: Long = 0L
)

data class BatteryState(
    val levelPercent: Int = 85,
    val isCharging: Boolean = false,
    val showBanner: Boolean = false
)

data class AudioActivityState(
    val isAudioActive: Boolean = false,
    val modeLabel: String = "Audio Aktif"
)

sealed interface ActiveIslandMode {
    val stackKey: String
    val shortLabel: String

    data object Idle : ActiveIslandMode {
        override val stackKey: String = "idle"
        override val shortLabel: String = "Online • 24/7"
    }

    data class IncomingCall(val call: IncomingCallState) : ActiveIslandMode {
        override val stackKey: String = "call:${call.key}"
        override val shortLabel: String = "Panggilan"
    }

    data class NotificationAlert(val item: NotificationItem) : ActiveIslandMode {
        override val stackKey: String = "notif:${item.key}"
        override val shortLabel: String = item.appName
    }

    data class DownloadProgress(val download: DownloadProgressState) : ActiveIslandMode {
        override val stackKey: String = "download:${download.key}"
        override val shortLabel: String = "Unduhan ${download.progressPercent}%"
    }

    data class MediaPlayback(val media: MediaState) : ActiveIslandMode {
        override val stackKey: String = "media"
        override val shortLabel: String = media.appName.ifBlank { "Musik" }
    }

    data class ScreenRecording(val recording: ScreenRecordingState) : ActiveIslandMode {
        override val stackKey: String = "recording"
        override val shortLabel: String = "Rekam Layar"
    }

    data class TimerLive(val timer: TimerState) : ActiveIslandMode {
        override val stackKey: String = "timer"
        override val shortLabel: String = timer.label
    }

    data class StopwatchLive(val stopwatch: StopwatchState) : ActiveIslandMode {
        override val stackKey: String = "stopwatch"
        override val shortLabel: String = "Stopwatch"
    }

    data class BatteryAlert(val battery: BatteryState) : ActiveIslandMode {
        override val stackKey: String = "battery"
        override val shortLabel: String = "Baterai ${battery.levelPercent}%"
    }

    data class AudioIndicator(val audio: AudioActivityState) : ActiveIslandMode {
        override val stackKey: String = "audio"
        override val shortLabel: String = "Audio"
    }

    data object QuickPanel : ActiveIslandMode {
        override val stackKey: String = "quick_panel"
        override val shortLabel: String = "Panel Cepat"
    }
}
