package com.nexusliquid.app.ui.screens

import android.os.Build
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.permissions.PermissionSnapshot
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette

@Composable
fun PermissionsScreen(
    permissionSnapshot: PermissionSnapshot,
    onRequestPostNotifications: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "Permissions Guide",
                subtitle = "Minimal permissions — no Accessibility Service or Root",
                onBack = onBack
            )
        }

        item {
            PermissionActionCard(
                title = "1. Display Over Other Apps",
                granted = permissionSnapshot.overlayGranted,
                description = "Required to render the Liquid Glass Dynamic Island above One UI status bar and apps.",
                buttonLabel = if (permissionSnapshot.overlayGranted) "Granted — Review" else "Grant Overlay Access",
                onClick = { PermissionManager.openOverlaySettings(context) }
            )
        }

        item {
            PermissionActionCard(
                title = "2. Notification Access",
                granted = permissionSnapshot.notificationAccessGranted,
                description = "Required so NotificationListenerService and MediaSessionManager receive live alerts & music locally.",
                buttonLabel = if (permissionSnapshot.notificationAccessGranted) "Granted — Review" else "Enable Notification Access",
                onClick = { PermissionManager.openNotificationListenerSettings(context) }
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PermissionActionCard(
                    title = "3. Foreground Service Notification (Android 13+)",
                    granted = permissionSnapshot.postNotificationsGranted,
                    description = "Keeps the Dynamic Island Foreground Service compliant with Android 13+ background rules.",
                    buttonLabel = if (permissionSnapshot.postNotificationsGranted) "Granted" else "Allow Notification",
                    onClick = onRequestPostNotifications
                )
            }
        }

        item {
            PermissionActionCard(
                title = "4. Samsung One UI Battery Unrestricted (Recommended)",
                granted = permissionSnapshot.batteryOptimizationIgnored,
                description = "Prevents Samsung One UI Device Care from sleeping NEXUS LIQUID so pop-ups fire immediately.",
                buttonLabel = if (permissionSnapshot.batteryOptimizationIgnored) "Unrestricted" else "Set Unrestricted",
                onClick = { PermissionManager.openBatteryOptimizationSettings(context) }
            )
        }
    }
}

@Composable
private fun PermissionActionCard(
    title: String,
    granted: Boolean,
    description: String,
    buttonLabel: String,
    onClick: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val statusColor = if (granted) Color(0xFF10B981) else Color(0xFFF59E0B)

    LiquidGlassCard(accentColor = statusColor) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = if (granted) "Granted" else "Required",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = statusColor
            )
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = description,
            fontSize = 13.sp,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(14.dp))
        LiquidGlassButton(
            text = buttonLabel,
            onClick = onClick,
            primary = !granted,
            accentColor = statusColor,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
