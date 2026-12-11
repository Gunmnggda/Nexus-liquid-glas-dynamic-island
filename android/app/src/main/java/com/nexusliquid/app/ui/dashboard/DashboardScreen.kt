package com.nexusliquid.app.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.AppRoute
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.overlay.LiquidGlassIslandOverlay
import com.nexusliquid.app.permissions.PermissionSnapshot
import com.nexusliquid.app.ui.components.DashboardMenuRow
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassChip
import com.nexusliquid.app.ui.components.LiquidGlassSwitch
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    settings: IslandSettings,
    permissionSnapshot: PermissionSnapshot,
    mediaSessionManager: MediaSessionManager,
    onToggleService: (Boolean) -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val activeStack by LiveActivityManager.activeStack.collectAsState()
    val activeMode by LiveActivityManager.activeMode.collectAsState()
    val stackedBack by LiveActivityManager.stackedBackModes.collectAsState()
    val notificationHistory by LiveActivityManager.notificationHistory.collectAsState()
    val mediaState by mediaSessionManager.mediaState.collectAsState()
    var previewExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Header NEXUS LIQUID
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "NEXUS LIQUID",
                        style = MaterialTheme.typography.headlineMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "Dynamic Island Liquid Glass · Samsung One UI",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    palette.accent.copy(alpha = 0.28f),
                                    palette.orbPrimary.copy(alpha = 0.24f)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.36f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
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
                                settings.isServiceEnabled && settings.suppressSystemHeadsUp -> "Aktif · Pop-up bawaan sistem disembunyikan"
                                settings.isServiceEnabled -> "Lapisan Liquid Glass aktif di atas layar"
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
                                    Color.Black.copy(alpha = 0.42f),
                                    palette.orbPrimary.copy(alpha = 0.16f),
                                    Color.Black.copy(alpha = 0.48f)
                                )
                            )
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(20.dp))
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

        // 4. Kontrol Cepat Tumpukan & Timer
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

        // 5. Panel Aktivitas Langsung Khusus Beranda (tanpa menduplikasi tab lain!)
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
