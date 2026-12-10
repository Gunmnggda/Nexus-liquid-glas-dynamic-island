package com.nexusliquid.app.model

import android.app.PendingIntent
import android.graphics.Bitmap

enum class DesignPreset(val displayName: String, val subtitle: String) {
    IOS_INSPIRED("iOS Inspired", "Obsidian smoked glass with razor-sharp specular edge"),
    ULTRA_MINIMAL("Ultra Minimal", "Sleek frameless glass capsule shaped around punch-hole"),
    PREMIUM_FROSTED("Premium Frosted", "Balanced Liquid Glass diffusion with adaptive glow"),
    NEON_GLASS("Neon Glass", "High-luminance prism edge with atmospheric bloom")
}

enum class GlassThemeMode(val displayName: String, val subtitle: String) {
    PURE_LIQUID_GLASS("Pure Liquid Glass", "Deep obsidian glass with crystal icy highlights"),
    PURPLE_GLASS("Purple Glass", "Cosmic amethyst depth with soft violet refraction"),
    PINK_GLASS("Pink Glass", "Velvet rose quartz glass with luminous magenta rim"),
    BLUE_GLASS("Blue Glass", "Abyssal sapphire depth with electric cerulean glow"),
    CRYSTAL_GLASS("Crystal Glass", "High-clarity diamond frost with prismatic sheen")
}

enum class NotificationPriorityFilter(val displayName: String) {
    ALL("All Notifications"),
    HIGH_AND_DEFAULT("Default & High Priority"),
    IMPORTANT_ONLY("High / Urgent Only")
}

enum class NotificationAnimStyle(val displayName: String) {
    SPRING_MORPH("Spring Morph"),
    FADE_SLIDE("Fade & Slide"),
    GLOW_PULSE("Liquid Glow Pulse")
}

enum class ExpandAnimationStyle(val displayName: String) {
    SPRING("Spring Physics"),
    SMOOTH_EASE("Smooth Ease"),
    SNAPPY("Snappy Pop")
}

data class IslandSettings(
    val isServiceEnabled: Boolean = false,
    val autoStartOnBoot: Boolean = true,
    val designPreset: DesignPreset = DesignPreset.PREMIUM_FROSTED,
    val glassTheme: GlassThemeMode = GlassThemeMode.PURE_LIQUID_GLASS,

    // A. Size & Shape
    val capsuleWidthDp: Float = 184f,
    val capsuleHeightDp: Float = 36f,
    val expandedWidthDp: Float = 356f,
    val expandedHeightDp: Float = 152f,
    val cornerRadiusDp: Float = 24f,

    // B. Position & Samsung Cutout
    val offsetXdp: Float = 0f,
    val offsetYdp: Float = 8f,
    val statusBarMarginDp: Float = 4f,
    val punchHoleOffsetDp: Float = 0f,

    // C. Transparency, Opacity & Border Intensity
    val backgroundAlpha: Float = 0.68f,
    val transparency: Float = 0.88f,
    val borderAlpha: Float = 0.45f,
    val borderIntensity: Float = 0.72f,
    val glassStrength: Float = 0.80f,

    // D. Blur & Frosted Glass
    val blurIntensityDp: Float = 26f,
    val frostedStrength: Float = 0.75f,
    val miniBlurDp: Float = 22f,
    val expandedBlurDp: Float = 30f,

    // E. Color & Glow
    val backgroundColorHex: Long = 0xFF0A1020,
    val borderColorHex: Long = 0xFFFFFFFF,
    val glowColorHex: Long = 0xFF38BDF8,
    val glowIntensity: Float = 0.68f,
    val adaptiveGlowFromApp: Boolean = true,

    // F. Animation
    val animationSpeedMultiplier: Float = 1.0f,
    val springDamping: Float = 0.76f,
    val fadeDurationMs: Int = 180,
    val expandStyle: ExpandAnimationStyle = ExpandAnimationStyle.SPRING,
    val collapseSpeedMultiplier: Float = 1.0f,
    val animationIntensity: Float = 1.0f,
    val notificationAnimStyle: NotificationAnimStyle = NotificationAnimStyle.SPRING_MORPH,

    // Notification & Privacy
    val notificationDurationSec: Float = 5.0f,
    val hideNotificationContent: Boolean = false,
    val iconOnlyMode: Boolean = false,
    val showNotificationPreview: Boolean = true,
    val priorityFilter: NotificationPriorityFilter = NotificationPriorityFilter.ALL,
    val enabledAppPackages: Set<String> = DEFAULT_ENABLED_PACKAGES,

    // Saved User Custom Preset Flag
    val hasSavedCustomPreset: Boolean = false
) {
    companion object {
        val DEFAULT_ENABLED_PACKAGES = setOf(
            "com.whatsapp",
            "com.whatsapp.w4b",
            "com.instagram.android",
            "org.telegram.messenger",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.zhiliaoapp.musically",
            "com.ss.android.ugc.trill",
            "com.google.android.gm"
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
    val audioOutputDevice: String = "Phone Speaker",
    val accentColorHex: Long = 0xFF38BDF8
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
    val showBannerUntilMs: Long = 0L
)

data class AudioActivityState(
    val isAudioActive: Boolean = false,
    val modeLabel: String = "Audio Output"
)

sealed interface ActiveIslandMode {
    data object Idle : ActiveIslandMode
    data class NotificationAlert(val item: NotificationItem) : ActiveIslandMode
    data class MediaPlayback(val media: MediaState) : ActiveIslandMode
    data class ScreenRecording(val recording: ScreenRecordingState) : ActiveIslandMode
    data class TimerLive(val timer: TimerState) : ActiveIslandMode
    data class StopwatchLive(val stopwatch: StopwatchState) : ActiveIslandMode
    data class BatteryAlert(val battery: BatteryState) : ActiveIslandMode
    data class AudioIndicator(val audio: AudioActivityState) : ActiveIslandMode
}
