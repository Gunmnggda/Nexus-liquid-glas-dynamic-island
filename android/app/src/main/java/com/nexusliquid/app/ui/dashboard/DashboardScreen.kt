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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Security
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
import com.nexusliquid.app.live.LiveActivityManager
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
    onToggleService: (Boolean) -> Unit,
    onNavigate: (AppRoute) -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val activeMode by LiveActivityManager.activeMode.collectAsState()
    val notificationHistory by LiveActivityManager.notificationHistory.collectAsState()
    var previewExpanded by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Crystal NEXUS LIQUID Brand Header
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
                        text = "100% Liquid Glass Dynamic Island · Samsung One UI",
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

        // 2. Dynamic Island Service Status Card
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = if (settings.isServiceEnabled) "Dynamic Island Active" else "Dynamic Island Paused",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = when {
                                !permissionSnapshot.overlayGranted -> "Overlay permission needed to float above apps"
                                !permissionSnapshot.notificationAccessGranted -> "Notification Access needed for live alerts"
                                settings.isServiceEnabled -> "Frosted glass overlay active · Samsung shade preserved"
                                else -> "Enable switch to launch floating Liquid Glass capsule"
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

        // 3. Live Dynamic Island Preview Stage
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Live Island Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = settings.glassTheme.displayName,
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
                        .padding(vertical = 24.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    LiquidGlassIslandOverlay(
                        settings = settings,
                        activeMode = activeMode,
                        notificationCount = notificationHistory.size,
                        isExpanded = previewExpanded,
                        onToggleExpand = { previewExpanded = !previewExpanded },
                        onCollapse = { previewExpanded = false },
                        onHidePopupOnly = {
                            previewExpanded = false
                            LiveActivityManager.dismissCurrentPopupOnly()
                        },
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
                        text = if (previewExpanded) "Collapse" else "Expand Pill",
                        onClick = { previewExpanded = !previewExpanded },
                        primary = false,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Liquid Center (${notificationHistory.size})",
                        onClick = { LiveActivityManager.openNotificationCenter() },
                        primary = true,
                        icon = Icons.Rounded.Layers,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 4. Quick Controls & Notification Status
        item {
            LiquidGlassCard(accentColor = palette.secondaryAccent) {
                Text(
                    text = "Quick Controls & Notification Status",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "${notificationHistory.size} active in Samsung panel · ${settings.enabledAppPackages.size} monitored apps",
                    fontSize = 12.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(12.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassChip(
                        label = "5m Focus Timer",
                        selected = false,
                        onClick = { LiveActivityManager.startTimer(300L, "5m Focus") }
                    )
                    LiquidGlassChip(
                        label = "Customize Island",
                        selected = false,
                        onClick = { onNavigate(AppRoute.ISLAND) }
                    )
                    LiquidGlassChip(
                        label = "Liquid Themes",
                        selected = false,
                        onClick = { onNavigate(AppRoute.APPEARANCE) }
                    )
                    LiquidGlassChip(
                        label = "Music Sync",
                        selected = false,
                        onClick = { onNavigate(AppRoute.MUSIC_PLAYER) }
                    )
                }
            }
        }

        // 5. Feature Navigation Cards
        item {
            DashboardMenuRow(
                icon = Icons.Rounded.AutoAwesome,
                title = "Advanced Island Customizer",
                subtitle = "${settings.capsuleWidthDp.toInt()}×${settings.capsuleHeightDp.toInt()}dp · Blur ${settings.blurIntensityDp.toInt()}dp · Border ${(settings.borderIntensity * 100).toInt()}%",
                accentColor = palette.accent,
                onClick = { onNavigate(AppRoute.ISLAND) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.Notifications,
                title = "Notifications & Liquid Center",
                subtitle = "${settings.enabledAppPackages.size} apps · Samsung notification history preserved",
                accentColor = Color(0xFF22D3EE),
                onClick = { onNavigate(AppRoute.NOTIFICATIONS) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.Palette,
                title = "Appearance & 5 Glass Themes",
                subtitle = "${settings.glassTheme.displayName} · ${settings.designPreset.displayName}",
                accentColor = Color(0xFFA855F7),
                onClick = { onNavigate(AppRoute.APPEARANCE) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.MusicNote,
                title = "Music Player",
                subtitle = "MediaSession live equalizer for Spotify & YouTube Music",
                accentColor = Color(0xFF22C55E),
                onClick = { onNavigate(AppRoute.MUSIC_PLAYER) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.Timer,
                title = "Live Activities",
                subtitle = "Screen recording, Timer, Stopwatch, Battery & Audio",
                accentColor = Color(0xFFF59E0B),
                onClick = { onNavigate(AppRoute.LIVE_ACTIVITIES) }
            )
        }

        item {
            DashboardMenuRow(
                icon = Icons.Rounded.Security,
                title = "Settings, Permissions & Privacy",
                subtitle = if (permissionSnapshot.allCoreGranted) {
                    "All core permissions granted · Samsung One UI ready"
                } else {
                    "Action needed: Grant Overlay & Notification Access"
                },
                accentColor = if (permissionSnapshot.allCoreGranted) Color(0xFF10B981) else Color(0xFFF43F5E),
                onClick = { onNavigate(AppRoute.SETTINGS) }
            )
        }
    }
}
