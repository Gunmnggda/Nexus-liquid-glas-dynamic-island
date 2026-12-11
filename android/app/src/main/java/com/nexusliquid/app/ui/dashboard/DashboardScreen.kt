package com.nexusliquid.app.ui.dashboard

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.AppRoute
import com.nexusliquid.app.BuildConfig
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.overlay.LiquidGlassIslandOverlay
import com.nexusliquid.app.permissions.PermissionSnapshot
import com.nexusliquid.app.tools.QuickToolsManager
import com.nexusliquid.app.ui.components.DashboardMenuRow
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassChip
import com.nexusliquid.app.ui.components.LiquidGlassSlider
import com.nexusliquid.app.ui.components.LiquidGlassSwitch
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    settings: IslandSettings,
    permissionSnapshot: PermissionSnapshot,
    mediaSessionManager: MediaSessionManager,
    onToggleService: (Boolean) -> Unit,
    onCheckUpdates: () -> Unit = {},
    onNavigate: (AppRoute) -> Unit
) {
    val context = LocalContext.current
    val palette = LocalLiquidGlassPalette.current
    val activeStack by LiveActivityManager.activeStack.collectAsState()
    val activeMode by LiveActivityManager.activeMode.collectAsState()
    val stackedBack by LiveActivityManager.stackedBackModes.collectAsState()
    val notificationHistory by LiveActivityManager.notificationHistory.collectAsState()
    val mediaState by mediaSessionManager.mediaState.collectAsState()
    val monitor by QuickToolsManager.monitor.collectAsState()
    val brightnessPercent by QuickToolsManager.brightnessPercent.collectAsState()
    val torchOn by QuickToolsManager.torchEnabled.collectAsState()
    val wifiOn by QuickToolsManager.wifiEnabled.collectAsState()
    val btOn by QuickToolsManager.bluetoothEnabled.collectAsState()
    var previewExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header Crown & Status Online • 24/7
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        palette.accent.copy(alpha = 0.42f),
                                        palette.orbPrimary.copy(alpha = 0.32f)
                                    )
                                )
                            )
                            .border(1.1.dp, palette.borderTint.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "NEXUS",
                            tint = Color(0xFFF3E8FF),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "NEXUS Dynamic Island",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                            color = palette.textPrimary
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (settings.isServiceEnabled) Color(0xFF22C55E) else Color(0xFFF59E0B))
                            )
                            Text(
                                text = if (settings.isServiceEnabled) "Online • 24/7 · Obsidian Liquid" else "Siaga · Ketuk untuk mengaktifkan",
                                fontSize = 11.5.sp,
                                color = if (settings.isServiceEnabled) Color(0xFF4ADE80) else palette.textSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 2. Saklar Utama Layanan Dynamic Island
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = if (settings.isServiceEnabled) "Dynamic Island Aktif" else "Dynamic Island Nonaktif",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = when {
                                !permissionSnapshot.overlayGranted -> "Izin Tampilkan di Atas Aplikasi diperlukan"
                                !permissionSnapshot.notificationAccessGranted -> "Aktifkan Akses Notifikasi untuk membaca pesan & musik"
                                settings.isServiceEnabled && settings.suppressSystemHeadsUp ->
                                    "Aktif · Transparansi ${(settings.backgroundAlpha * 100).toInt()}% · Blokir pop-up bawaan"
                                settings.isServiceEnabled ->
                                    "Aktif · Transparansi ${(settings.backgroundAlpha * 100).toInt()}%"
                                else -> "Nyalakan saklar untuk menjalankan Dynamic Island"
                            },
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }
                    LiquidGlassSwitch(
                        checked = settings.isServiceEnabled,
                        onCheckedChange = onToggleService,
                        accentColor = palette.accent
                    )
                }
            }
        }

        // Banner Peringatan Izin (hanya muncul bila izin inti belum lengkap)
        if (!permissionSnapshot.allCoreGranted) {
            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Security,
                    title = "Lengkapi Izin Wajib Terlebih Dahulu",
                    subtitle = "Ketuk untuk mengaktifkan Overlay & Akses Notifikasi",
                    accentColor = Color(0xFFF43F5E),
                    onClick = { onNavigate(AppRoute.PERMISSIONS) }
                )
            }
        }

        // 3. Panggung Pratinjau Langsung + Tumpukan Aktivitas
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pratinjau Langsung Island",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (activeStack.size > 1) "${activeStack.size} Bertumpuk" else settings.glassTheme.displayName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.accent
                    )
                }
                Spacer(Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF04030A),
                                    palette.orbPrimary.copy(alpha = 0.22f),
                                    Color(0xFF060411)
                                )
                            )
                        )
                        .border(1.dp, palette.accent.copy(alpha = 0.38f), RoundedCornerShape(20.dp))
                        .padding(vertical = 22.dp, horizontal = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassIslandOverlay(
                        settings = settings,
                        activeMode = activeMode,
                        activeStack = activeStack,
                        stackedBackModes = stackedBack,
                        notificationCount = notificationHistory.size,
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
                        onPlayPause = { mediaSessionManager.togglePlayPause() },
                        onNextTrack = { mediaSessionManager.skipNext() },
                        onPrevTrack = { mediaSessionManager.skipPrevious() },
                        onLaunchMediaApp = { mediaSessionManager.launchPlayerApp() },
                        onToggleTimerPause = { LiveActivityManager.toggleTimerPause() },
                        onStopTimer = { LiveActivityManager.stopTimer() },
                        onToggleStopwatch = {
                            if (LiveActivityManager.stopwatch.value.isRunning) {
                                LiveActivityManager.pauseStopwatch()
                            } else {
                                LiveActivityManager.startOrResumeStopwatch()
                            }
                        },
                        onResetStopwatch = { LiveActivityManager.resetStopwatch() }
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (previewExpanded) "Kecilkan" else "Perbesar",
                        onClick = { previewExpanded = !previewExpanded },
                        primary = false,
                        modifier = Modifier.weight(1f)
                    )
                    if (stackedBack.isNotEmpty()) {
                        LiquidGlassButton(
                            text = "Tukar",
                            onClick = {
                                LiveActivityManager.swapToNextActivity()
                                ActivityFeedbackManager.showInfo(
                                    title = "Tumpukan Ditukar",
                                    message = "Menampilkan aktivitas di belakang ke bagian depan Island."
                                )
                            },
                            primary = false,
                            icon = Icons.Rounded.SwapHoriz,
                            modifier = Modifier.weight(0.9f)
                        )
                    }
                    LiquidGlassButton(
                        text = "Pusat (${notificationHistory.size})",
                        onClick = { LiveActivityManager.openNotificationCenter() },
                        primary = true,
                        icon = Icons.Rounded.Layers,
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }
        }

        // 4. Panel Cepat & Monitoring Perangkat (Sesuai Konsep NEXUS Dynamic Island)
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Panel Cepat & Monitoring",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = monitor.networkLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF4ADE80)
                    )
                }
                Spacer(Modifier.height(12.dp))

                // 4 Tombol Navigasi Cepat (Home, Monitoring, Alat Cepat, Pengaturan)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    DashboardQuickTile(
                        icon = Icons.Rounded.Home,
                        label = "Beranda",
                        active = true,
                        accent = palette.accent,
                        onClick = {}
                    )
                    DashboardQuickTile(
                        icon = Icons.Rounded.Analytics,
                        label = "Monitoring",
                        active = false,
                        accent = Color(0xFF38BDF8),
                        onClick = { onNavigate(AppRoute.LIVE_ACTIVITIES) }
                    )
                    DashboardQuickTile(
                        icon = Icons.Rounded.Build,
                        label = "Alat Cepat",
                        active = activeMode == com.nexusliquid.app.model.ActiveIslandMode.QuickPanel,
                        accent = Color(0xFFC084FC),
                        onClick = {
                            LiveActivityManager.openQuickPanelMode()
                            previewExpanded = true
                            ActivityFeedbackManager.showSuccess(
                                title = "Panel Cepat Dibuka",
                                message = "Panel Cepat aktif di Dynamic Island."
                            )
                        }
                    )
                    DashboardQuickTile(
                        icon = Icons.Rounded.Settings,
                        label = "Pengaturan",
                        active = false,
                        accent = palette.secondaryAccent,
                        onClick = { onNavigate(AppRoute.SETTINGS) }
                    )
                }

                Spacer(Modifier.height(10.dp))

                // Slider Kecerahan Layar Nyata
                LiquidGlassSlider(
                    label = "Kecerahan Layar",
                    valueText = "${brightnessPercent}%",
                    value = brightnessPercent.toFloat(),
                    valueRange = 5f..100f,
                    onValueChange = { v -> QuickToolsManager.setBrightnessPercent(context, v.toInt()) },
                    accentColor = palette.accent
                )

                Spacer(Modifier.height(6.dp))

                // Tombol Aksi Perangkat Keras Nyata (Wi-Fi, Bluetooth, Senter, Pesawat)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HardwareQuickChip(
                        icon = Icons.Rounded.Wifi,
                        label = "Wi-Fi",
                        active = wifiOn,
                        accent = Color(0xFF38BDF8),
                        onClick = { QuickToolsManager.openWifiPanel(context) }
                    )
                    HardwareQuickChip(
                        icon = Icons.Rounded.Bluetooth,
                        label = "Bluetooth",
                        active = btOn,
                        accent = Color(0xFFA855F7),
                        onClick = { QuickToolsManager.openBluetoothSettings(context) }
                    )
                    HardwareQuickChip(
                        icon = Icons.Rounded.FlashlightOn,
                        label = if (torchOn) "Senter: Nyala" else "Senter",
                        active = torchOn,
                        accent = Color(0xFFFBBF24),
                        onClick = { QuickToolsManager.toggleFlashlight(context) }
                    )
                    HardwareQuickChip(
                        icon = Icons.Rounded.AirplanemodeActive,
                        label = "Pesawat",
                        active = false,
                        accent = palette.secondaryAccent,
                        onClick = { QuickToolsManager.openAirplaneSettings(context) }
                    )
                }

                Spacer(Modifier.height(12.dp))

                // Kartu Monitoring RAM, Baterai & Suhu Langsung
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TelemetryMiniBox(
                        icon = Icons.Rounded.Memory,
                        label = "RAM Terpakai",
                        value = "${monitor.ramUsedPercent}%",
                        subValue = "${monitor.ramUsedMb} / ${monitor.ramTotalMb} MB",
                        accent = Color(0xFFC084FC),
                        modifier = Modifier.weight(1f)
                    )
                    TelemetryMiniBox(
                        icon = Icons.Rounded.BatteryChargingFull,
                        label = if (monitor.isCharging) "Mengisi Daya" else "Baterai & Suhu",
                        value = "${monitor.batteryPercent}%",
                        subValue = String.format(Locale.US, "%.1f°C", monitor.batteryTempC),
                        accent = Color(0xFF22C55E),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. Kontrol Cepat Tumpukan & Timer
        item {
            LiquidGlassCard(accentColor = palette.secondaryAccent) {
                Text(
                    text = "Kontrol Cepat & Tumpukan",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Uji langsung tumpukan di belakang Island atau geser kapsul untuk menukar aktivitas.",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassChip(
                        label = "Panel Cepat Island",
                        selected = activeMode == com.nexusliquid.app.model.ActiveIslandMode.QuickPanel,
                        onClick = {
                            if (activeMode == com.nexusliquid.app.model.ActiveIslandMode.QuickPanel) {
                                LiveActivityManager.closeQuickPanelMode()
                            } else {
                                LiveActivityManager.openQuickPanelMode()
                                previewExpanded = true
                            }
                        }
                    )
                    LiquidGlassChip(
                        label = "Timer Fokus 5m",
                        selected = false,
                        onClick = {
                            LiveActivityManager.startTimer(300L, "Fokus 5m")
                            ActivityFeedbackManager.showSuccess(
                                title = "Timer Fokus Dimulai",
                                message = "Timer hitung mundur 5 menit aktif di Dynamic Island."
                            )
                        }
                    )
                    LiquidGlassChip(
                        label = "Mulai Stopwatch",
                        selected = false,
                        onClick = {
                            LiveActivityManager.startOrResumeStopwatch()
                            ActivityFeedbackManager.showSuccess(
                                title = "Stopwatch Dimulai",
                                message = "Stopwatch kini berjalan di Dynamic Island."
                            )
                        }
                    )
                    if (stackedBack.isNotEmpty()) {
                        LiquidGlassChip(
                            label = "Tukar Tumpukan (${activeStack.size})",
                            selected = true,
                            onClick = {
                                LiveActivityManager.swapToNextActivity()
                                ActivityFeedbackManager.showInfo(
                                    title = "Tumpukan Ditukar",
                                    message = "Berpindah ke aktivitas berikutnya."
                                )
                            }
                        )
                    }
                }
            }
        }

        // 6. Cek Pembaruan Aplikasi (GitHub Release Otomatis)
        item {
            DashboardMenuRow(
                icon = Icons.Rounded.SystemUpdate,
                title = "Pembaruan Aplikasi (v${BuildConfig.VERSION_NAME})",
                subtitle = "Periksa rilis terbaru GitHub dan perbarui otomatis",
                accentColor = Color(0xFFA855F7),
                onClick = onCheckUpdates
            )
        }

        // 7. Panel Aktivitas Langsung Khusus Beranda
        item {
            DashboardMenuRow(
                icon = Icons.Rounded.MusicNote,
                title = "Pemutar Musik",
                subtitle = if (mediaState.isActive) {
                    "${mediaState.title} · ${mediaState.appName}"
                } else {
                    "Kontrol Spotify, YouTube Music & Samsung Music"
                },
                accentColor = Color(0xFF22C55E),
                onClick = { onNavigate(AppRoute.MUSIC_PLAYER) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.Timer,
                title = "Aktivitas Langsung",
                subtitle = "Timer, Stopwatch, Perekaman Layar, Baterai & Audio",
                accentColor = Color(0xFFF59E0B),
                onClick = { onNavigate(AppRoute.LIVE_ACTIVITIES) }
            )
        }
    }
}

@Composable
private fun DashboardQuickTile(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(accent.copy(alpha = 0.72f), Color(0xFF6D28D9).copy(alpha = 0.65f)))
                    else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.10f), Color.White.copy(alpha = 0.04f)))
                )
                .border(
                    width = 1.dp,
                    color = if (active) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.18f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(21.dp)
            )
        }
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (active) Color.White else Color.White.copy(alpha = 0.72f),
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Composable
private fun HardwareQuickChip(
    icon: ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) accent.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
            .border(
                width = 0.9.dp,
                color = if (active) accent.copy(alpha = 0.78f) else Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (active) accent else Color.White.copy(alpha = 0.85f),
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.5.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
private fun TelemetryMiniBox(
    icon: ImageVector,
    label: String,
    value: String,
    subValue: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .border(0.85.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(15.dp))
            Text(
                text = label,
                color = Color.White.copy(alpha = 0.74f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = value,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subValue,
            color = accent,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

