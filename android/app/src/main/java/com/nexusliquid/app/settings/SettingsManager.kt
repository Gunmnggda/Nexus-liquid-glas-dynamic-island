package com.nexusliquid.app.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.nexusliquid.app.model.DesignPreset
import com.nexusliquid.app.model.ExpandAnimationStyle
import com.nexusliquid.app.model.GlassThemeMode
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationAnimStyle
import com.nexusliquid.app.model.NotificationPriorityFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.nexusDataStore: DataStore<Preferences> by preferencesDataStore(name = "nexus_liquid_prefs_v3")

class SettingsManager(private val context: Context) {

    private object Keys {
        val SERVICE_ENABLED = booleanPreferencesKey("service_enabled")
        val AUTO_START_BOOT = booleanPreferencesKey("auto_start_boot")
        val DESIGN_PRESET = stringPreferencesKey("design_preset")
        val GLASS_THEME = stringPreferencesKey("glass_theme")

        // A. Ukuran
        val CAPSULE_WIDTH = floatPreferencesKey("capsule_width")
        val CAPSULE_HEIGHT = floatPreferencesKey("capsule_height")
        val EXPANDED_WIDTH = floatPreferencesKey("expanded_width")
        val EXPANDED_HEIGHT = floatPreferencesKey("expanded_height")
        val CORNER_RADIUS = floatPreferencesKey("corner_radius")

        // B. Posisi & Cutout Kamera
        val OFFSET_X = floatPreferencesKey("offset_x")
        val OFFSET_Y = floatPreferencesKey("offset_y")
        val STATUS_BAR_MARGIN = floatPreferencesKey("status_bar_margin")
        val PUNCH_HOLE_OFFSET = floatPreferencesKey("punch_hole_offset")
        val AVOID_CENTER_CUTOUT = booleanPreferencesKey("avoid_center_cutout")
        val CAMERA_CUTOUT_WIDTH = floatPreferencesKey("camera_cutout_width")

        // C. Transparansi & Border
        val BG_ALPHA = floatPreferencesKey("bg_alpha")
        val TRANSPARENCY = floatPreferencesKey("transparency")
        val BORDER_ALPHA = floatPreferencesKey("border_alpha")
        val BORDER_INTENSITY = floatPreferencesKey("border_intensity")
        val GLASS_STRENGTH = floatPreferencesKey("glass_strength")

        // D. Blur
        val BLUR_INTENSITY = floatPreferencesKey("blur_intensity")
        val FROSTED_STRENGTH = floatPreferencesKey("frosted_strength")
        val MINI_BLUR = floatPreferencesKey("mini_blur")
        val EXPANDED_BLUR = floatPreferencesKey("expanded_blur")

        // E. Warna & Glow
        val BG_COLOR = longPreferencesKey("bg_color")
        val BORDER_COLOR = longPreferencesKey("border_color")
        val GLOW_COLOR = longPreferencesKey("glow_color")
        val GLOW_INTENSITY = floatPreferencesKey("glow_intensity")
        val ADAPTIVE_GLOW = booleanPreferencesKey("adaptive_glow")

        // F. Animasi
        val ANIM_SPEED = floatPreferencesKey("anim_speed")
        val SPRING_DAMPING = floatPreferencesKey("spring_damping")
        val FADE_DURATION = intPreferencesKey("fade_duration")
        val EXPAND_STYLE = stringPreferencesKey("expand_style")
        val COLLAPSE_SPEED = floatPreferencesKey("collapse_speed")
        val ANIM_INTENSITY = floatPreferencesKey("anim_intensity")
        val NOTIF_ANIM_STYLE = stringPreferencesKey("notif_anim_style")

        // Notifikasi, Anti Pop-up & Privasi
        val NOTIF_DURATION = floatPreferencesKey("notif_duration")
        val HIDE_CONTENT = booleanPreferencesKey("hide_content")
        val ICON_ONLY = booleanPreferencesKey("icon_only")
        val SHOW_PREVIEW = booleanPreferencesKey("show_preview")
        val AUTO_EXPAND_POPUP = booleanPreferencesKey("auto_expand_popup")
        val SUPPRESS_SYSTEM_HEADSUP = booleanPreferencesKey("suppress_system_headsup")
        val INSTANT_REPLACE_HEADSUP = booleanPreferencesKey("instant_replace_headsup")
        val PRIORITY_FILTER = stringPreferencesKey("priority_filter")
        val ENABLED_PACKAGES = stringSetPreferencesKey("enabled_packages")

        // Custom saved preset snapshot
        val HAS_SAVED_CUSTOM = booleanPreferencesKey("has_saved_custom")
        val SAVED_SNAPSHOT_WIDTH = floatPreferencesKey("saved_width")
        val SAVED_SNAPSHOT_HEIGHT = floatPreferencesKey("saved_height")
        val SAVED_SNAPSHOT_RADIUS = floatPreferencesKey("saved_radius")
        val SAVED_SNAPSHOT_ALPHA = floatPreferencesKey("saved_alpha")
        val SAVED_SNAPSHOT_BLUR = floatPreferencesKey("saved_blur")
        val SAVED_SNAPSHOT_GLOW = longPreferencesKey("saved_glow")
    }

    private fun readFromPreferences(prefs: Preferences): IslandSettings {
        val presetName = prefs[Keys.DESIGN_PRESET] ?: DesignPreset.PREMIUM_FROSTED.name
        val themeName = prefs[Keys.GLASS_THEME] ?: GlassThemeMode.PURPLE_GLASS.name
        val priorityName = prefs[Keys.PRIORITY_FILTER] ?: NotificationPriorityFilter.ALL.name
        val expandName = prefs[Keys.EXPAND_STYLE] ?: ExpandAnimationStyle.SPRING.name
        val notifAnimName = prefs[Keys.NOTIF_ANIM_STYLE] ?: NotificationAnimStyle.SPRING_MORPH.name

        return IslandSettings(
            isServiceEnabled = prefs[Keys.SERVICE_ENABLED] ?: false,
            autoStartOnBoot = prefs[Keys.AUTO_START_BOOT] ?: true,
            designPreset = runCatching { DesignPreset.valueOf(presetName) }.getOrDefault(DesignPreset.PREMIUM_FROSTED),
            glassTheme = runCatching { GlassThemeMode.valueOf(themeName) }.getOrDefault(GlassThemeMode.PURPLE_GLASS),
            capsuleWidthDp = prefs[Keys.CAPSULE_WIDTH] ?: 208f,
            capsuleHeightDp = prefs[Keys.CAPSULE_HEIGHT] ?: 36f,
            expandedWidthDp = prefs[Keys.EXPANDED_WIDTH] ?: 358f,
            expandedHeightDp = prefs[Keys.EXPANDED_HEIGHT] ?: 160f,
            cornerRadiusDp = prefs[Keys.CORNER_RADIUS] ?: 24f,
            offsetXdp = prefs[Keys.OFFSET_X] ?: 0f,
            offsetYdp = prefs[Keys.OFFSET_Y] ?: 6f,
            statusBarMarginDp = prefs[Keys.STATUS_BAR_MARGIN] ?: 4f,
            punchHoleOffsetDp = prefs[Keys.PUNCH_HOLE_OFFSET] ?: 0f,
            avoidCenterCameraCutout = prefs[Keys.AVOID_CENTER_CUTOUT] ?: true,
            cameraCutoutWidthDp = prefs[Keys.CAMERA_CUTOUT_WIDTH] ?: 32f,
            backgroundAlpha = prefs[Keys.BG_ALPHA] ?: 0.90f,
            transparency = prefs[Keys.TRANSPARENCY] ?: 0.94f,
            borderAlpha = prefs[Keys.BORDER_ALPHA] ?: 0.68f,
            borderIntensity = prefs[Keys.BORDER_INTENSITY] ?: 0.92f,
            glassStrength = prefs[Keys.GLASS_STRENGTH] ?: 0.88f,
            blurIntensityDp = prefs[Keys.BLUR_INTENSITY] ?: 20f,
            frostedStrength = prefs[Keys.FROSTED_STRENGTH] ?: 0.72f,
            miniBlurDp = prefs[Keys.MINI_BLUR] ?: 16f,
            expandedBlurDp = prefs[Keys.EXPANDED_BLUR] ?: 24f,
            backgroundColorHex = prefs[Keys.BG_COLOR] ?: 0xFF080612L,
            borderColorHex = prefs[Keys.BORDER_COLOR] ?: 0xFFC084FCL,
            glowColorHex = prefs[Keys.GLOW_COLOR] ?: 0xFFA855F7L,
            glowIntensity = prefs[Keys.GLOW_INTENSITY] ?: 0.86f,
            adaptiveGlowFromApp = prefs[Keys.ADAPTIVE_GLOW] ?: true,
            animationSpeedMultiplier = prefs[Keys.ANIM_SPEED] ?: 1.0f,
            springDamping = prefs[Keys.SPRING_DAMPING] ?: 0.76f,
            fadeDurationMs = prefs[Keys.FADE_DURATION] ?: 180,
            expandStyle = runCatching { ExpandAnimationStyle.valueOf(expandName) }.getOrDefault(ExpandAnimationStyle.SPRING),
            collapseSpeedMultiplier = prefs[Keys.COLLAPSE_SPEED] ?: 1.0f,
            animationIntensity = prefs[Keys.ANIM_INTENSITY] ?: 1.0f,
            notificationAnimStyle = runCatching { NotificationAnimStyle.valueOf(notifAnimName) }.getOrDefault(NotificationAnimStyle.SPRING_MORPH),
            notificationDurationSec = prefs[Keys.NOTIF_DURATION] ?: 5.0f,
            hideNotificationContent = prefs[Keys.HIDE_CONTENT] ?: false,
            iconOnlyMode = prefs[Keys.ICON_ONLY] ?: false,
            showNotificationPreview = prefs[Keys.SHOW_PREVIEW] ?: true,
            autoExpandNotificationPopup = prefs[Keys.AUTO_EXPAND_POPUP] ?: true,
            suppressSystemHeadsUp = prefs[Keys.SUPPRESS_SYSTEM_HEADSUP] ?: true,
            instantReplaceHeadsUpWithoutAdb = prefs[Keys.INSTANT_REPLACE_HEADSUP] ?: true,
            priorityFilter = runCatching { NotificationPriorityFilter.valueOf(priorityName) }.getOrDefault(NotificationPriorityFilter.ALL),
            enabledAppPackages = prefs[Keys.ENABLED_PACKAGES] ?: IslandSettings.DEFAULT_ENABLED_PACKAGES,
            hasSavedCustomPreset = prefs[Keys.HAS_SAVED_CUSTOM] ?: false
        )
    }

    val settingsFlow: Flow<IslandSettings> = context.nexusDataStore.data.map(::readFromPreferences)

    suspend fun update(transform: (IslandSettings) -> IslandSettings) {
        context.nexusDataStore.edit { prefs ->
            val current = readFromPreferences(prefs)
            val next = transform(current)
            prefs[Keys.SERVICE_ENABLED] = next.isServiceEnabled
            prefs[Keys.AUTO_START_BOOT] = next.autoStartOnBoot
            prefs[Keys.DESIGN_PRESET] = next.designPreset.name
            prefs[Keys.GLASS_THEME] = next.glassTheme.name

            prefs[Keys.CAPSULE_WIDTH] = next.capsuleWidthDp
            prefs[Keys.CAPSULE_HEIGHT] = next.capsuleHeightDp
            prefs[Keys.EXPANDED_WIDTH] = next.expandedWidthDp
            prefs[Keys.EXPANDED_HEIGHT] = next.expandedHeightDp
            prefs[Keys.CORNER_RADIUS] = next.cornerRadiusDp

            prefs[Keys.OFFSET_X] = next.offsetXdp
            prefs[Keys.OFFSET_Y] = next.offsetYdp
            prefs[Keys.STATUS_BAR_MARGIN] = next.statusBarMarginDp
            prefs[Keys.PUNCH_HOLE_OFFSET] = next.punchHoleOffsetDp
            prefs[Keys.AVOID_CENTER_CUTOUT] = next.avoidCenterCameraCutout
            prefs[Keys.CAMERA_CUTOUT_WIDTH] = next.cameraCutoutWidthDp

            prefs[Keys.BG_ALPHA] = next.backgroundAlpha
            prefs[Keys.TRANSPARENCY] = next.transparency
            prefs[Keys.BORDER_ALPHA] = next.borderAlpha
            prefs[Keys.BORDER_INTENSITY] = next.borderIntensity
            prefs[Keys.GLASS_STRENGTH] = next.glassStrength

            prefs[Keys.BLUR_INTENSITY] = next.blurIntensityDp
            prefs[Keys.FROSTED_STRENGTH] = next.frostedStrength
            prefs[Keys.MINI_BLUR] = next.miniBlurDp
            prefs[Keys.EXPANDED_BLUR] = next.expandedBlurDp

            prefs[Keys.BG_COLOR] = next.backgroundColorHex
            prefs[Keys.BORDER_COLOR] = next.borderColorHex
            prefs[Keys.GLOW_COLOR] = next.glowColorHex
            prefs[Keys.GLOW_INTENSITY] = next.glowIntensity
            prefs[Keys.ADAPTIVE_GLOW] = next.adaptiveGlowFromApp

            prefs[Keys.ANIM_SPEED] = next.animationSpeedMultiplier
            prefs[Keys.SPRING_DAMPING] = next.springDamping
            prefs[Keys.FADE_DURATION] = next.fadeDurationMs
            prefs[Keys.EXPAND_STYLE] = next.expandStyle.name
            prefs[Keys.COLLAPSE_SPEED] = next.collapseSpeedMultiplier
            prefs[Keys.ANIM_INTENSITY] = next.animationIntensity
            prefs[Keys.NOTIF_ANIM_STYLE] = next.notificationAnimStyle.name

            prefs[Keys.NOTIF_DURATION] = next.notificationDurationSec
            prefs[Keys.HIDE_CONTENT] = next.hideNotificationContent
            prefs[Keys.ICON_ONLY] = next.iconOnlyMode
            prefs[Keys.SHOW_PREVIEW] = next.showNotificationPreview
            prefs[Keys.AUTO_EXPAND_POPUP] = next.autoExpandNotificationPopup
            prefs[Keys.SUPPRESS_SYSTEM_HEADSUP] = next.suppressSystemHeadsUp
            prefs[Keys.INSTANT_REPLACE_HEADSUP] = next.instantReplaceHeadsUpWithoutAdb
            prefs[Keys.PRIORITY_FILTER] = next.priorityFilter.name
            prefs[Keys.ENABLED_PACKAGES] = next.enabledAppPackages
            prefs[Keys.HAS_SAVED_CUSTOM] = next.hasSavedCustomPreset
        }
    }

    suspend fun applyDesignPreset(preset: DesignPreset) {
        update { current ->
            when (preset) {
                DesignPreset.IOS_INSPIRED -> current.copy(
                    designPreset = preset,
                    capsuleWidthDp = 188f,
                    capsuleHeightDp = 34f,
                    expandedWidthDp = 348f,
                    expandedHeightDp = 150f,
                    cornerRadiusDp = 26f,
                    backgroundAlpha = 0.88f,
                    transparency = 0.94f,
                    borderAlpha = 0.28f,
                    borderIntensity = 0.45f,
                    miniBlurDp = 16f,
                    expandedBlurDp = 24f,
                    backgroundColorHex = 0xFF06080FL,
                    glowColorHex = 0xFF60A5FAL,
                    glowIntensity = 0.40f,
                    adaptiveGlowFromApp = false
                )
                DesignPreset.ULTRA_MINIMAL -> current.copy(
                    designPreset = preset,
                    capsuleWidthDp = 176f,
                    capsuleHeightDp = 32f,
                    expandedWidthDp = 338f,
                    expandedHeightDp = 140f,
                    cornerRadiusDp = 20f,
                    backgroundAlpha = 0.80f,
                    transparency = 0.90f,
                    borderAlpha = 0.24f,
                    borderIntensity = 0.38f,
                    miniBlurDp = 14f,
                    expandedBlurDp = 20f,
                    backgroundColorHex = 0xFF090C15L,
                    glowColorHex = 0xFF94A3B8L,
                    glowIntensity = 0.30f,
                    adaptiveGlowFromApp = false
                )
                DesignPreset.PREMIUM_FROSTED -> current.copy(
                    designPreset = preset,
                    capsuleWidthDp = 208f,
                    capsuleHeightDp = 36f,
                    expandedWidthDp = 358f,
                    expandedHeightDp = 160f,
                    cornerRadiusDp = 24f,
                    backgroundAlpha = 0.90f,
                    transparency = 0.94f,
                    borderAlpha = 0.68f,
                    borderIntensity = 0.92f,
                    miniBlurDp = 16f,
                    expandedBlurDp = 24f,
                    backgroundColorHex = 0xFF080612L,
                    borderColorHex = 0xFFC084FCL,
                    glowColorHex = 0xFFA855F7L,
                    glowIntensity = 0.86f,
                    adaptiveGlowFromApp = true
                )
                DesignPreset.NEON_GLASS -> current.copy(
                    designPreset = preset,
                    capsuleWidthDp = 212f,
                    capsuleHeightDp = 38f,
                    expandedWidthDp = 362f,
                    expandedHeightDp = 164f,
                    cornerRadiusDp = 26f,
                    backgroundAlpha = 0.88f,
                    transparency = 0.94f,
                    borderAlpha = 0.78f,
                    borderIntensity = 0.98f,
                    miniBlurDp = 18f,
                    expandedBlurDp = 26f,
                    backgroundColorHex = 0xFF070514L,
                    borderColorHex = 0xFFD8B4FEL,
                    glowColorHex = 0xFFC084FCL,
                    glowIntensity = 0.94f,
                    adaptiveGlowFromApp = true
                )
            }
        }
    }

    suspend fun applyGlassTheme(theme: GlassThemeMode) {
        update { current ->
            when (theme) {
                GlassThemeMode.PURE_LIQUID_GLASS -> current.copy(
                    glassTheme = theme,
                    backgroundColorHex = 0xFF060914L,
                    borderColorHex = 0xFFFFFFFFL,
                    glowColorHex = 0xFF38BDF8L,
                    backgroundAlpha = 0.88f,
                    borderAlpha = 0.56f,
                    borderIntensity = 0.82f
                )
                GlassThemeMode.PURPLE_GLASS -> current.copy(
                    glassTheme = theme,
                    backgroundColorHex = 0xFF080612L,
                    borderColorHex = 0xFFC084FCL,
                    glowColorHex = 0xFFA855F7L,
                    backgroundAlpha = 0.90f,
                    borderAlpha = 0.68f,
                    borderIntensity = 0.92f
                )
                GlassThemeMode.PINK_GLASS -> current.copy(
                    glassTheme = theme,
                    backgroundColorHex = 0xFF140714L,
                    borderColorHex = 0xFFF9A8D4L,
                    glowColorHex = 0xFFEC4899L,
                    backgroundAlpha = 0.88f,
                    borderAlpha = 0.64f,
                    borderIntensity = 0.88f
                )
                GlassThemeMode.BLUE_GLASS -> current.copy(
                    glassTheme = theme,
                    backgroundColorHex = 0xFF060E1EL,
                    borderColorHex = 0xFF93C5FDL,
                    glowColorHex = 0xFF3B82F6L,
                    backgroundAlpha = 0.88f,
                    borderAlpha = 0.62f,
                    borderIntensity = 0.86f
                )
                GlassThemeMode.CRYSTAL_GLASS -> current.copy(
                    glassTheme = theme,
                    backgroundColorHex = 0xFF0B1322L,
                    borderColorHex = 0xFFE0F2FEL,
                    glowColorHex = 0xFF7DD3FCL,
                    backgroundAlpha = 0.84f,
                    borderAlpha = 0.72f,
                    borderIntensity = 0.94f
                )
            }
        }
    }

    suspend fun saveCustomPresetSnapshot() {
        context.nexusDataStore.edit { prefs ->
            val current = readFromPreferences(prefs)
            prefs[Keys.HAS_SAVED_CUSTOM] = true
            prefs[Keys.SAVED_SNAPSHOT_WIDTH] = current.capsuleWidthDp
            prefs[Keys.SAVED_SNAPSHOT_HEIGHT] = current.capsuleHeightDp
            prefs[Keys.SAVED_SNAPSHOT_RADIUS] = current.cornerRadiusDp
            prefs[Keys.SAVED_SNAPSHOT_ALPHA] = current.backgroundAlpha
            prefs[Keys.SAVED_SNAPSHOT_BLUR] = current.blurIntensityDp
            prefs[Keys.SAVED_SNAPSHOT_GLOW] = current.glowColorHex
        }
    }

    suspend fun resetDefaults() {
        update { current ->
            IslandSettings(
                isServiceEnabled = current.isServiceEnabled,
                autoStartOnBoot = current.autoStartOnBoot,
                enabledAppPackages = current.enabledAppPackages,
                hasSavedCustomPreset = current.hasSavedCustomPreset
            )
        }
    }

    suspend fun toggleAppPackage(packageName: String, enabled: Boolean) {
        update { current ->
            val updated = current.enabledAppPackages.toMutableSet()
            if (enabled) updated.add(packageName) else updated.remove(packageName)
            current.copy(enabledAppPackages = updated)
        }
    }
}
