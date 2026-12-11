package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nexusliquid.app.AppRoute
import com.nexusliquid.app.BuildConfig
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.permissions.PermissionSnapshot
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.DashboardMenuRow
import com.nexusliquid.app.ui.components.GlassSwitchRow
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassDialog
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch

@Composable
fun SettingsHubScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager,
    permissionSnapshot: PermissionSnapshot,
    onCheckUpdates: () -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val scope = rememberCoroutineScope()
    var showApkDialog by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize().safeDrawingPadding()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                LiquidGlassTopHeader(
                    title = "Pengaturan & Sistem",
                    subtitle = "Izin, pembaruan otomatis GitHub, privasi & informasi APK"
                )
            }

            item {
                LiquidGlassCard(accentColor = palette.accent) {
                    Text(
                        text = "Perilaku Sistem",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    GlassSwitchRow(
                        title = "Mulai Otomatis Saat Ponsel Menyala",
                        subtitle = "Pulihkan Dynamic Island otomatis setelah ponsel Galaxy dinyalakan ulang",
                        checked = settings.autoStartOnBoot,
                        onCheckedChange = { checked ->
                            scope.launch {
                                settingsManager.update { it.copy(autoStartOnBoot = checked) }
                                ActivityFeedbackManager.showSuccess(
                                    title = if (checked) "Auto-Start Diaktifkan" else "Auto-Start Dimatikan",
                                    message = if (checked) "Dynamic Island akan pulih otomatis saat ponsel menyala." else "Layanan tidak dijalankan otomatis saat boot."
                                )
                            }
                        }
                    )
                }
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.SystemUpdate,
                    title = "Periksa Pembaruan Otomatis GitHub",
                    subtitle = "Versi terpasang v${BuildConfig.VERSION_NAME} · Cek rilis APK Release terbaru",
                    accentColor = Color(0xFF38BDF8),
                    onClick = onCheckUpdates
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Security,
                    title = "Panduan Izin & Anti Pop-up",
                    subtitle = if (permissionSnapshot.allCoreGranted) {
                        "Izin Overlay & Akses Notifikasi aktif"
                    } else {
                        "Perlu tindakan: Aktifkan Overlay & Akses Notifikasi"
                    },
                    accentColor = if (permissionSnapshot.allCoreGranted) Color(0xFF10B981) else Color(0xFFF43F5E),
                    onClick = { onNavigate(AppRoute.PERMISSIONS) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Lock,
                    title = "Privasi & Keamanan Notifikasi",
                    subtitle = "Arsitektur tanpa hapus riwayat · Panduan Pop-up Samsung",
                    accentColor = Color(0xFF22D3EE),
                    onClick = { onNavigate(AppRoute.PRIVACY) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Code,
                    title = "Rilis APK Release Langsung (Tanpa ZIP)",
                    subtitle = "GitHub Releases menerbitkan file .apk siap pasang otomatis",
                    accentColor = palette.accent,
                    onClick = { showApkDialog = true }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Info,
                    title = "Tentang Aplikasi & Kompatibilitas",
                    subtitle = "NEXUS LIQUID v${BuildConfig.VERSION_NAME} · Samsung Galaxy One UI",
                    accentColor = Color(0xFF94A3B8),
                    onClick = { onNavigate(AppRoute.ABOUT) }
                )
            }
        }

        LiquidGlassDialog(
            visible = showApkDialog,
            title = "Rilis APK Release GitHub (Tanpa ZIP)",
            message = "Setiap pembaruan yang didorong ke GitHub otomatis membangun hanya file APK Release dan menerbitkannya langsung di halaman GitHub Releases tanpa dibungkus ZIP, sehingga langsung bisa diunduh dan diperbarui otomatis di dalam APK.",
            confirmLabel = "Mengerti",
            dismissLabel = "Tutup",
            accentColor = palette.accent,
            onConfirm = { showApkDialog = false },
            onDismiss = { showApkDialog = false }
        )
    }
}
