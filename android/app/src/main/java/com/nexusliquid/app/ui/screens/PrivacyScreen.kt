package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.GlassSwitchRow
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch

@Composable
fun PrivacyScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager,
    onBack: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val context = LocalContext.current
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
                title = "Privacy & Notification Safety",
                subtitle = "Non-destructive Samsung One UI notification handling",
                onBack = onBack
            )
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Non-Destructive Notification Architecture", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "NEXUS LIQUID never deletes notifications automatically and never modifies Samsung SystemUI or Quick Settings. Every notification remains safely stored in your Samsung Notification Panel unless you manually clear it inside the Liquid Glass Notification Center.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("100% On-Device Processing", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "NEXUS LIQUID has no INTERNET permission in AndroidManifest.xml. All notifications, sender avatars, and media metadata stay strictly in local device memory.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                GlassSwitchRow(
                    title = "Hide Notification Content",
                    subtitle = "Mask message body & sender photo in pop-ups and Notification Center until you open the app",
                    checked = settings.hideNotificationContent,
                    onCheckedChange = { v ->
                        scope.launch { settingsManager.update { it.copy(hideNotificationContent = v) } }
                    }
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Prevent Duplicate Heads-Up Pop-ups on Samsung", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "To keep notifications in Samsung's Notification Panel while avoiding double floating pop-up banners:\n\n1. Open Samsung Settings -> Notifications -> Notification pop-up style.\n2. Disable Brief pop-ups / Edge lighting for apps previewed via NEXUS LIQUID.\n3. Do NOT turn off app notifications globally — keeping them enabled preserves full history in your Samsung panel and Quick Settings.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "Open Samsung Notification Settings",
                    onClick = { PermissionManager.openSamsungBriefPopupSettings(context) },
                    primary = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
