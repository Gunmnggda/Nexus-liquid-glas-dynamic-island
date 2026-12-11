package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.model.DesignPreset
import com.nexusliquid.app.model.GlassThemeMode
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.GlassSliderControl
import com.nexusliquid.app.ui.components.GlassSwitchRow
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch

private val THEME_PREVIEW_SWATCHES = mapOf(
    GlassThemeMode.PURE_LIQUID_GLASS to Pair(Color(0xFF0A1020), Color(0xFF38BDF8)),
    GlassThemeMode.PURPLE_GLASS to Pair(Color(0xFF140E26), Color(0xFFA855F7)),
    GlassThemeMode.PINK_GLASS to Pair(Color(0xFF1E0F1D), Color(0xFFEC4899)),
    GlassThemeMode.BLUE_GLASS to Pair(Color(0xFF09152A), Color(0xFF3B82F6)),
    GlassThemeMode.CRYSTAL_GLASS to Pair(Color(0xFF142138), Color(0xFF7DD3FC))
)

private val CUSTOM_GLOW_SWATCHES = listOf(
    0xFF38BDF8L,
    0xFFA855F7L,
    0xFFEC4899L,
    0xFF3B82F6L,
    0xFF7DD3FCL,
    0xFF22D3EEL
)

@Composable
fun AppearanceScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager,
    onBack: (() -> Unit)? = null
) {
    val palette = LocalLiquidGlassPalette.current
    val scope = rememberCoroutineScope()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "Tampilan & Tema",
                subtitle = "5 tema Liquid Glass menyelaraskan tampilan Island & seluruh aplikasi",
                onBack = onBack
            )
        }

        // 5 Tema Liquid Glass
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Tema Liquid Glass", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    GlassThemeMode.entries.forEach { theme ->
                        val selected = settings.glassTheme == theme
                        val swatch = THEME_PREVIEW_SWATCHES[theme] ?: Pair(Color(0xFF0A1020), Color(0xFF38BDF8))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        if (selected) listOf(swatch.second.copy(alpha = 0.24f), swatch.first.copy(alpha = 0.55f))
                                        else listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.02f))
                                    )
                                )
                                .border(
                                    width = 1.dp,
                                    color = if (selected) swatch.second else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    scope.launch {
                                        settingsManager.applyGlassTheme(theme)
                                        ActivityFeedbackManager.showSuccess(
                                            title = "Tema Diterapkan",
                                            message = "${theme.displayName} kini aktif di seluruh aplikasi."
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(swatch.first, swatch.second)))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = theme.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.textPrimary
                                )
                                Text(
                                    text = theme.subtitle,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                            if (selected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Aktif",
                                    tint = swatch.second,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4 Preset Desain
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Preset Desain", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DesignPreset.entries.forEach { preset ->
                        val selected = settings.designPreset == preset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) palette.accent.copy(alpha = 0.20f)
                                    else Color.White.copy(alpha = 0.05f)
                                )
                                .border(
                                    1.dp,
                                    if (selected) palette.accent else Color.White.copy(alpha = 0.14f),
                                    RoundedCornerShape(16.dp)
                                )
                                .clickable {
                                    scope.launch {
                                        settingsManager.applyDesignPreset(preset)
                                        ActivityFeedbackManager.showSuccess(
                                            title = "Preset Desain Aktif",
                                            message = "Gaya ${preset.displayName} telah diterapkan ke Island."
                                        )
                                    }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.displayName,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (selected) Color.White else palette.textPrimary
                                )
                                Text(
                                    text = preset.subtitle,
                                    fontSize = 11.sp,
                                    color = palette.textSecondary
                                )
                            }
                            if (selected) {
                                Icon(Icons.Rounded.Check, null, tint = palette.accent, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        // Pengaturan Efek Kaca
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Transparansi, Blur, Border & Glow", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                GlassSliderControl(
                    label = "Transparansi Latar",
                    valueText = "${(settings.backgroundAlpha * 100).toInt()}%",
                    value = settings.backgroundAlpha,
                    valueRange = 0.35f..0.98f,
                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(backgroundAlpha = v) } } }
                )
                GlassSliderControl(
                    label = "Blur Kaca Buram (Android 12+)",
                    valueText = "${settings.blurIntensityDp.toInt()} dp",
                    value = settings.blurIntensityDp,
                    valueRange = 0f..36f,
                    onValueChange = { v ->
                        scope.launch {
                            settingsManager.update {
                                it.copy(
                                    blurIntensityDp = v,
                                    miniBlurDp = v * 0.85f,
                                    expandedBlurDp = (v + 4f).coerceAtMost(36f)
                                )
                            }
                        }
                    }
                )
                GlassSliderControl(
                    label = "Intensitas Garis Border",
                    valueText = "${(settings.borderIntensity * 100).toInt()}%",
                    value = settings.borderIntensity,
                    valueRange = 0.25f..1.25f,
                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(borderIntensity = v) } } }
                )
                GlassSliderControl(
                    label = "Intensitas Cahaya Glow",
                    valueText = "${(settings.glowIntensity * 100).toInt()}%",
                    value = settings.glowIntensity,
                    valueRange = 0f..1f,
                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(glowIntensity = v) } } }
                )
                GlassSwitchRow(
                    title = "Glow Adaptif Aplikasi",
                    subtitle = "Sesuaikan warna glow otomatis untuk WhatsApp, Spotify & Instagram",
                    checked = settings.adaptiveGlowFromApp,
                    onCheckedChange = { v -> scope.launch { settingsManager.update { it.copy(adaptiveGlowFromApp = v) } } }
                )
                Spacer(Modifier.height(8.dp))
                Text("Warna Aksen Glow", fontSize = 12.sp, color = palette.textSecondary)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CUSTOM_GLOW_SWATCHES.forEach { hex ->
                        val selected = settings.glowColorHex == hex
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) Color.White else Color.White.copy(alpha = 0.22f),
                                    shape = CircleShape
                                )
                                .clickable {
                                    scope.launch {
                                        settingsManager.update { it.copy(glowColorHex = hex) }
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
