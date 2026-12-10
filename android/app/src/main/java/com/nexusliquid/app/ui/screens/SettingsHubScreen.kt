package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Timer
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
                    title = "Settings & System",
                    subtitle = "Permissions, Samsung One UI compatibility, help & APK build"
                )
            }

            item {
                LiquidGlassCard(accentColor = palette.accent) {
                    Text("General Behavior", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                    Spacer(Modifier.height(4.dp))
                    GlassSwitchRow(
                        title = "Auto-Start on Device Boot",
                        subtitle = "Restore Dynamic Island automatically after Galaxy restart",
                        checked = settings.autoStartOnBoot,
                        onCheckedChange = { checked ->
                            scope.launch { settingsManager.update { it.copy(autoStartOnBoot = checked) } }
                        }
                    )
                }
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Security,
                    title = "Permissions & Setup Guide",
                    subtitle = if (permissionSnapshot.allCoreGranted) {
                        "Overlay & Notification Access active"
                    } else {
                        "Action needed: Grant Overlay & Notification Access"
                    },
                    accentColor = if (permissionSnapshot.allCoreGranted) Color(0xFF10B981) else Color(0xFFF43F5E),
                    onClick = { onNavigate(AppRoute.PERMISSIONS) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Lock,
                    title = "Privacy & Notification Safety",
                    subtitle = "Non-destructive notifications · Samsung Brief Pop-up guide",
                    accentColor = Color(0xFF22D3EE),
                    onClick = { onNavigate(AppRoute.PRIVACY) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.MusicNote,
                    title = "Music Player Controller",
                    subtitle = "Spotify, YouTube Music & Samsung Music live session",
                    accentColor = Color(0xFF22C55E),
                    onClick = { onNavigate(AppRoute.MUSIC_PLAYER) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Timer,
                    title = "Live Activities Hub",
                    subtitle = "Timer, Stopwatch, Screen Recording & Battery status",
                    accentColor = Color(0xFFF59E0B),
                    onClick = { onNavigate(AppRoute.LIVE_ACTIVITIES) }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Code,
                    title = "GitHub Sync & APK Build Pipeline",
                    subtitle = "Automated Debug & Release APK workflow on GitHub Actions",
                    accentColor = palette.accent,
                    onClick = { showApkDialog = true }
                )
            }

            item {
                DashboardMenuRow(
                    icon = Icons.Rounded.Info,
                    title = "About, Help & Samsung Compatibility",
                    subtitle = "NEXUS LIQUID v${BuildConfig.VERSION_NAME} · Galaxy A & S One UI",
                    accentColor = Color(0xFF94A3B8),
                    onClick = { onNavigate(AppRoute.ABOUT) }
                )
            }
        }

        LiquidGlassDialog(
            visible = showApkDialog,
            title = "GitHub Sync & Automated APK Build",
            message = "Push this repository from AI Studio to GitHub. The root workflow .github/workflows/android-apk.yml automatically builds nexus-liquid-apks (Debug & Release APK) inside Actions.",
            confirmLabel = "Got It",
            dismissLabel = "Close",
            accentColor = palette.accent,
            onConfirm = { showApkDialog = false },
            onDismiss = { showApkDialog = false }
        )
    }
}
