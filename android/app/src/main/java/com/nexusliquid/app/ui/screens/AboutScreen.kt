package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.BuildConfig
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette

@Composable
fun AboutScreen(
    onBack: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "About & Samsung One UI",
                subtitle = "Native Kotlin & Jetpack Compose architecture",
                onBack = onBack
            )
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("NEXUS LIQUID · v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Native Kotlin & Jetpack Compose Dynamic Island engineered for Samsung Galaxy A Series & Galaxy S Series running One UI (Android 8.0 Oreo API 26 through Android 15 API 35).",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Samsung One UI Optimizations", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Display Cutout Alignment: Uses LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS (API 30+) and SHORT_EDGES (API 28+) so the capsule wraps naturally around centered Infinity-O punch-hole cameras.\n" +
                        "• Safe Touch Boundaries: Overlay stays strictly in the top status bar zone with FLAG_NOT_FOCUSABLE & FLAG_NOT_TOUCH_MODAL so navigation gestures and keyboards are never blocked.\n" +
                        "• Adaptive Frosted Blur: Uses native RenderEffect blur on Android 12+ (One UI 4+) with smooth gradient fallback on Android 8–11.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Android Platform Boundaries", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Non-Destructive Notification Center: NEXUS LIQUID reads active notifications via NotificationListenerService and mirrors them into a Liquid Glass Notification Center without altering SystemUI, Quick Settings, or Samsung's notification history.\n" +
                        "• Screen Recording Stop: Some Samsung One UI builds do not expose a PendingIntent action button on the screen recorder notification. When unavailable, NEXUS LIQUID displays the live timer and directs you to Quick Panel to stop.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }
    }
}
