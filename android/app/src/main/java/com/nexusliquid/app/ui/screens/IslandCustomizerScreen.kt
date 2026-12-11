package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.ExpandAnimationStyle
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationAnimStyle
import com.nexusliquid.app.overlay.LiquidGlassIslandOverlay
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.GlassSliderControl
import com.nexusliquid.app.ui.components.GlassSwitchRow
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassChip
import com.nexusliquid.app.ui.components.LiquidGlassDialog
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch
import java.util.Locale

private enum class CustomizerSection(val label: String) {
    SIZE("Ukuran"),
    POSITION("Posisi & Kamera"),
    TRANSPARENCY("Transparansi"),
    BLUR("Blur"),
    COLOR("Warna & Glow"),
    ANIMATION("Animasi")
}

private val BG_SWATCHES = listOf(0xFF0A1020L, 0xFF050609L, 0xFF1E0F1DL, 0xFF140E26L, 0xFF09152AL, 0xFF142138L)
private val BORDER_SWATCHES = listOf(0xFFFFFFFFL, 0xFF38BDF8L, 0xFFF9A8D4L, 0xFFC4B5FDL, 0xFFE0F2FEL)
private val GLOW_SWATCHES = listOf(0xFF38BDF8L, 0xFF22D3EEL, 0xFFA855F7L, 0xFFEC4899L, 0xFF3B82F6L, 0xFF7DD3FCL)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IslandCustomizerScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager
) {
    val palette = LocalLiquidGlassPalette.current
    val scope = rememberCoroutineScope()
    val activeStack by LiveActivityManager.activeStack.collectAsState()
    val activeMode by LiveActivityManager.activeMode.collectAsState()
    val stackedBack by LiveActivityManager.stackedBackModes.collectAsState()
    val history by LiveActivityManager.notificationHistory.collectAsState()
    var previewExpanded by remember { mutableStateOf(false) }
    var activeSection by remember { mutableStateOf(CustomizerSection.SIZE) }
    var statusBanner by remember { mutableStateOf<String?>(null) }
    var showResetDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Panggung Pratinjau Dynamic Island
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                LiquidGlassTopHeader(
                    title = "Kustomisasi Island",
                    subtitle = "Atur ukuran, posisi kamera tengah & efek kaca secara langsung"
                )
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    palette.orbPrimary.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.48f)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(24.dp))
                        .padding(vertical = 22.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassIslandOverlay(
                        settings = settings,
                        activeMode = activeMode,
                        activeStack = activeStack,
                        stackedBackModes = stackedBack,
                        notificationCount = history.size,
                        isExpanded = previewExpanded,
                        onToggleExpand = { previewExpanded = !previewExpanded },
                        onCollapse = { previewExpanded = false },
                        onHidePopupOnly = {
                            previewExpanded = false
                            LiveActivityManager.dismissCurrentPopupOnly()
                        },
                        onSwapStack = { LiveActivityManager.swapToNextActivity() },
                        onSelectStackActivity = { key -> LiveActivityManager.selectActivityByKey(key) },
                        onOpenNotificationCenter = {
                            previewExpanded = false
                            LiveActivityManager.openNotificationCenter()
                        },
                        onPlayPause = {},
                        onNextTrack = {},
                        onPrevTrack = {},
                        onLaunchMediaApp = {},
                        onToggleTimerPause = { LiveActivityManager.toggleTimerPause() },
                        onStopTimer = { LiveActivityManager.stopTimer() },
                        onToggleStopwatch = { LiveActivityManager.startOrResumeStopwatch() },
                        onResetStopwatch = { LiveActivityManager.resetStopwatch() }
                    )
                }
                if (statusBanner != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = statusBanner!!,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
            }

            // Tab Kategori A - F
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(CustomizerSection.entries) { section ->
                    LiquidGlassChip(
                        label = section.label,
                        selected = activeSection == section,
                        onClick = { activeSection = section },
                        accentColor = palette.accent
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 114.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    LiquidGlassCard(accentColor = palette.accent) {
                        when (activeSection) {
                            CustomizerSection.SIZE -> {
                                Text("Ukuran & Bentuk Kapsul", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                GlassSliderControl(
                                    label = "Lebar Kapsul Mini",
                                    valueText = "${settings.capsuleWidthDp.toInt()} dp",
                                    value = settings.capsuleWidthDp,
                                    valueRange = 140f..260f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(capsuleWidthDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Tinggi Kapsul Mini",
                                    valueText = "${settings.capsuleHeightDp.toInt()} dp",
                                    value = settings.capsuleHeightDp,
                                    valueRange = 28f..52f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(capsuleHeightDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Lebar Saat Diperbesar",
                                    valueText = "${settings.expandedWidthDp.toInt()} dp",
                                    value = settings.expandedWidthDp,
                                    valueRange = 280f..380f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(expandedWidthDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Tinggi Saat Diperbesar",
                                    valueText = "${settings.expandedHeightDp.toInt()} dp",
                                    value = settings.expandedHeightDp,
                                    valueRange = 120f..210f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(expandedHeightDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Kelengkungan Sudut",
                                    valueText = "${settings.cornerRadiusDp.toInt()} dp",
                                    value = settings.cornerRadiusDp,
                                    valueRange = 12f..32f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(cornerRadiusDp = v) } } }
                                )
                            }

                            CustomizerSection.POSITION -> {
                                Text("Posisi & Kamera Depan Samsung", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                GlassSwitchRow(
                                    title = "Hindari Kamera Tengah (Punch-Hole)",
                                    subtitle = "Beri celah aman di tengah kapsul agar ikon & teks tidak tertutup kamera depan",
                                    checked = settings.avoidCenterCameraCutout,
                                    onCheckedChange = { v -> scope.launch { settingsManager.update { it.copy(avoidCenterCameraCutout = v) } } }
                                )
                                if (settings.avoidCenterCameraCutout) {
                                    GlassSliderControl(
                                        label = "Lebar Celah Kamera",
                                        valueText = "${settings.cameraCutoutWidthDp.toInt()} dp",
                                        value = settings.cameraCutoutWidthDp,
                                        valueRange = 16f..52f,
                                        onValueChange = { v -> scope.launch { settingsManager.update { it.copy(cameraCutoutWidthDp = v) } } }
                                    )
                                }
                                GlassSliderControl(
                                    label = "Geser Horizontal (X)",
                                    valueText = "${settings.offsetXdp.toInt()} dp",
                                    value = settings.offsetXdp,
                                    valueRange = -80f..80f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(offsetXdp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Geser Vertikal (Y)",
                                    valueText = "${settings.offsetYdp.toInt()} dp",
                                    value = settings.offsetYdp,
                                    valueRange = 0f..48f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(offsetYdp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Margin Status Bar",
                                    valueText = "${settings.statusBarMarginDp.toInt()} dp",
                                    value = settings.statusBarMarginDp,
                                    valueRange = 0f..24f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(statusBarMarginDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Penyesuaian Halus Punch-Hole",
                                    valueText = "${settings.punchHoleOffsetDp.toInt()} dp",
                                    value = settings.punchHoleOffsetDp,
                                    valueRange = -36f..36f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(punchHoleOffsetDp = v) } } }
                                )
                            }

                            CustomizerSection.TRANSPARENCY -> {
                                Text("Transparansi, Opasitas & Border", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                GlassSliderControl(
                                    label = "Transparansi Latar",
                                    valueText = "${(settings.backgroundAlpha * 100).toInt()}%",
                                    value = settings.backgroundAlpha,
                                    valueRange = 0.35f..0.98f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(backgroundAlpha = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Opasitas Kaca",
                                    valueText = "${(settings.transparency * 100).toInt()}%",
                                    value = settings.transparency,
                                    valueRange = 0.45f..1.0f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(transparency = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Transparansi Border",
                                    valueText = "${(settings.borderAlpha * 100).toInt()}%",
                                    value = settings.borderAlpha,
                                    valueRange = 0.10f..0.90f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(borderAlpha = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Intensitas Cahaya Border",
                                    valueText = "${(settings.borderIntensity * 100).toInt()}%",
                                    value = settings.borderIntensity,
                                    valueRange = 0.25f..1.25f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(borderIntensity = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Kekuatan Bias Kaca",
                                    valueText = "${(settings.glassStrength * 100).toInt()}%",
                                    value = settings.glassStrength,
                                    valueRange = 0.0f..1.0f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(glassStrength = v) } } }
                                )
                            }

                            CustomizerSection.BLUR -> {
                                Text("Blur & Efek Kaca Buram", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                GlassSliderControl(
                                    label = "Blur Kaca Utama",
                                    valueText = "${settings.blurIntensityDp.toInt()} dp",
                                    value = settings.blurIntensityDp,
                                    valueRange = 0f..36f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(blurIntensityDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Kekuatan Frosted Glass",
                                    valueText = "${(settings.frostedStrength * 100).toInt()}%",
                                    value = settings.frostedStrength,
                                    valueRange = 0.0f..1.0f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(frostedStrength = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Blur Kapsul Mini",
                                    valueText = "${settings.miniBlurDp.toInt()} dp",
                                    value = settings.miniBlurDp,
                                    valueRange = 0f..36f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(miniBlurDp = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Blur Panel Diperbesar",
                                    valueText = "${settings.expandedBlurDp.toInt()} dp",
                                    value = settings.expandedBlurDp,
                                    valueRange = 0f..36f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(expandedBlurDp = v) } } }
                                )
                            }

                            CustomizerSection.COLOR -> {
                                Text("Warna & Pendar Cahaya", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(10.dp))
                                Text("Warna Latar Kaca", fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                ColorSwatchRow(BG_SWATCHES, settings.backgroundColorHex, palette.accent) { hex ->
                                    scope.launch { settingsManager.update { it.copy(backgroundColorHex = hex) } }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Warna Garis Border", fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                ColorSwatchRow(BORDER_SWATCHES, settings.borderColorHex, palette.accent) { hex ->
                                    scope.launch { settingsManager.update { it.copy(borderColorHex = hex) } }
                                }
                                Spacer(Modifier.height(12.dp))
                                Text("Warna Pendar (Glow)", fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                ColorSwatchRow(GLOW_SWATCHES, settings.glowColorHex, palette.accent) { hex ->
                                    scope.launch { settingsManager.update { it.copy(glowColorHex = hex) } }
                                }
                                Spacer(Modifier.height(10.dp))
                                GlassSliderControl(
                                    label = "Intensitas Glow",
                                    valueText = "${(settings.glowIntensity * 100).toInt()}%",
                                    value = settings.glowIntensity,
                                    valueRange = 0.0f..1.0f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(glowIntensity = v) } } }
                                )
                                GlassSwitchRow(
                                    title = "Glow Adaptif Warna Aplikasi",
                                    subtitle = "Sesuaikan pendar cahaya otomatis mengikuti warna aplikasi masuk",
                                    checked = settings.adaptiveGlowFromApp,
                                    onCheckedChange = { v -> scope.launch { settingsManager.update { it.copy(adaptiveGlowFromApp = v) } } }
                                )
                            }

                            CustomizerSection.ANIMATION -> {
                                Text("Fisika & Kehalusan Animasi", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                                Spacer(Modifier.height(6.dp))
                                GlassSliderControl(
                                    label = "Kecepatan Animasi",
                                    valueText = String.format(Locale.US, "%.1fx", settings.animationSpeedMultiplier),
                                    value = settings.animationSpeedMultiplier,
                                    valueRange = 0.6f..1.8f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(animationSpeedMultiplier = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Pantulan Pegas (Damping)",
                                    valueText = String.format(Locale.US, "%.2f", settings.springDamping),
                                    value = settings.springDamping,
                                    valueRange = 0.45f..0.95f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(springDamping = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Durasi Transisi Pudar",
                                    valueText = "${settings.fadeDurationMs} ms",
                                    value = settings.fadeDurationMs.toFloat(),
                                    valueRange = 80f..360f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(fadeDurationMs = v.toInt()) } } }
                                )
                                GlassSliderControl(
                                    label = "Kecepatan Menyusut",
                                    valueText = String.format(Locale.US, "%.1fx", settings.collapseSpeedMultiplier),
                                    value = settings.collapseSpeedMultiplier,
                                    valueRange = 0.6f..1.8f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(collapseSpeedMultiplier = v) } } }
                                )
                                GlassSliderControl(
                                    label = "Intensitas Animasi",
                                    valueText = "${(settings.animationIntensity * 100).toInt()}%",
                                    value = settings.animationIntensity,
                                    valueRange = 0.5f..1.5f,
                                    onValueChange = { v -> scope.launch { settingsManager.update { it.copy(animationIntensity = v) } } }
                                )
                                Spacer(Modifier.height(8.dp))
                                Text("Kurva Ekspansi", fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ExpandAnimationStyle.entries.forEach { style ->
                                        LiquidGlassChip(
                                            label = style.displayName,
                                            selected = settings.expandStyle == style,
                                            onClick = { scope.launch { settingsManager.update { it.copy(expandStyle = style) } } }
                                        )
                                    }
                                }
                                Spacer(Modifier.height(10.dp))
                                Text("Animasi Notifikasi", fontSize = 12.sp, color = palette.textSecondary)
                                Spacer(Modifier.height(6.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    NotificationAnimStyle.entries.forEach { style ->
                                        LiquidGlassChip(
                                            label = style.displayName,
                                            selected = settings.notificationAnimStyle == style,
                                            onClick = { scope.launch { settingsManager.update { it.copy(notificationAnimStyle = style) } } }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Tombol Aksi
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LiquidGlassButton(
                            text = "Reset",
                            onClick = { showResetDialog = true },
                            primary = false,
                            icon = Icons.Rounded.Refresh,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = "Simpan",
                            onClick = {
                                scope.launch {
                                    settingsManager.saveCustomPresetSnapshot()
                                    statusBanner = "Preset kustom berhasil disimpan"
                                    ActivityFeedbackManager.showSuccess(
                                        title = "Preset Kustom Disimpan",
                                        message = "Konfigurasi ukuran & efek kaca Anda berhasil disimpan."
                                    )
                                }
                            },
                            primary = false,
                            icon = Icons.Rounded.Save,
                            modifier = Modifier.weight(1f)
                        )
                        LiquidGlassButton(
                            text = "Terapkan",
                            onClick = {
                                statusBanner = "Perubahan disinkronkan ke overlay aktif"
                                ActivityFeedbackManager.showSuccess(
                                    title = "Kustomisasi Diterapkan",
                                    message = "Tampilan Dynamic Island langsung diperbarui."
                                )
                            },
                            primary = true,
                            icon = Icons.Rounded.Check,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        LiquidGlassDialog(
            visible = showResetDialog,
            title = "Reset Pengaturan Dynamic Island?",
            message = "Semua ukuran, posisi kamera Samsung, blur, transparansi, dan pengaturan animasi akan dikembalikan ke bawaan pabrik.",
            confirmLabel = "Reset",
            dismissLabel = "Pertahankan",
            accentColor = palette.accent,
            onConfirm = {
                showResetDialog = false
                scope.launch {
                    settingsManager.resetDefaults()
                    statusBanner = "Pengaturan dikembalikan ke bawaan pabrik"
                    ActivityFeedbackManager.showInfo(
                        title = "Pengaturan Direset",
                        message = "Konfigurasi Dynamic Island dikembalikan ke bawaan awal."
                    )
                }
            },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
private fun ColorSwatchRow(
    swatches: List<Long>,
    selectedHex: Long,
    accentColor: Color,
    onSelect: (Long) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        swatches.forEach { hex ->
            val selected = selectedHex == hex
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(hex))
                    .border(
                        width = if (selected) 2.5.dp else 1.dp,
                        color = if (selected) accentColor else Color.White.copy(alpha = 0.28f),
                        shape = CircleShape
                    )
                    .clickable { onSelect(hex) }
            )
        }
    }
}
