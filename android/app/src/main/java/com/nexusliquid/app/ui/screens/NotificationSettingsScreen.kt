package com.nexusliquid.app.ui.screens

import android.content.Intent
import android.content.pm.PackageManager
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationAnimStyle
import com.nexusliquid.app.model.NotificationPriorityFilter
import com.nexusliquid.app.settings.SettingsManager
import com.nexusliquid.app.ui.components.GlassSliderControl
import com.nexusliquid.app.ui.components.GlassSwitchRow
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassChip
import com.nexusliquid.app.ui.components.LiquidGlassNotificationPreviewCard
import com.nexusliquid.app.ui.components.LiquidGlassSwitch
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch

private data class InstalledAppEntry(
    val packageName: String,
    val appName: String
)

private val FEATURED_APPS = listOf(
    "com.whatsapp" to "WhatsApp",
    "com.instagram.android" to "Instagram",
    "org.telegram.messenger" to "Telegram",
    "com.facebook.katana" to "Facebook",
    "com.facebook.orca" to "Messenger",
    "com.zhiliaoapp.musically" to "TikTok",
    "com.google.android.gm" to "Gmail"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationSettingsScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager,
    onOpenNotificationCenter: () -> Unit = { LiveActivityManager.openNotificationCenter() },
    onClearAllDismissible: () -> Unit = { LiveActivityManager.userClearAllDismissible() },
    onDismissSingle: (String) -> Unit = { key -> LiveActivityManager.userDismissFromNotificationCenter(key) },
    onBack: (() -> Unit)? = null
) {
    val palette = LocalLiquidGlassPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val history by LiveActivityManager.notificationHistory.collectAsState()

    val installedApps = remember {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, PackageManager.MATCH_ALL)
        val featuredPkgs = FEATURED_APPS.map { it.first }.toSet()
        val others = resolved
            .mapNotNull { info ->
                val pkg = info.activityInfo.packageName
                if (pkg == context.packageName || featuredPkgs.contains(pkg)) null
                else InstalledAppEntry(pkg, info.loadLabel(pm).toString())
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }

        FEATURED_APPS.map { InstalledAppEntry(it.first, it.second) } + others
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "Notifications & Center",
                subtitle = "Samsung Notification Panel remains untouched and intact",
                onBack = onBack
            )
        }

        // Glass Notification Preview Sample
        item {
            LiquidGlassNotificationPreviewCard(
                appName = "WhatsApp",
                senderName = "Raka Pratama",
                messageBody = "Liquid Glass pop-up preview adapts dynamically to app glow while keeping Samsung's shade safe.",
                accentColor = Color(0xFF25D366),
                isContentHidden = settings.hideNotificationContent
            )
        }

        // Core Notification Settings
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                GlassSliderControl(
                    label = "Pop-up Display Duration",
                    valueText = "${settings.notificationDurationSec.toInt()}s",
                    value = settings.notificationDurationSec,
                    valueRange = 2f..12f,
                    onValueChange = { v ->
                        scope.launch { settingsManager.update { it.copy(notificationDurationSec = v) } }
                    }
                )
                GlassSwitchRow(
                    title = "Notification Preview Banner",
                    subtitle = "Display floating Liquid Glass pop-up when new alerts arrive",
                    checked = settings.showNotificationPreview,
                    onCheckedChange = { checked ->
                        scope.launch { settingsManager.update { it.copy(showNotificationPreview = checked) } }
                    }
                )
                GlassSwitchRow(
                    title = "Hide Message Content",
                    subtitle = "Show sender or app name only until tapped",
                    checked = settings.hideNotificationContent,
                    onCheckedChange = { checked ->
                        scope.launch { settingsManager.update { it.copy(hideNotificationContent = checked) } }
                    }
                )
                GlassSwitchRow(
                    title = "Icon-Only Compact Mode",
                    subtitle = "Show only the app badge inside the mini capsule",
                    checked = settings.iconOnlyMode,
                    onCheckedChange = { checked ->
                        scope.launch { settingsManager.update { it.copy(iconOnlyMode = checked) } }
                    }
                )
                Spacer(Modifier.height(8.dp))
                Text("Pop-up Animation Style", fontSize = 12.sp, color = palette.textSecondary)
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    NotificationAnimStyle.entries.forEach { anim ->
                        LiquidGlassChip(
                            label = anim.displayName,
                            selected = settings.notificationAnimStyle == anim,
                            onClick = { scope.launch { settingsManager.update { it.copy(notificationAnimStyle = anim) } } }
                        )
                    }
                }
            }
        }

        // Priority Filter
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text(
                    text = "Notification Priority Filter",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    NotificationPriorityFilter.entries.forEach { filter ->
                        val selected = settings.priorityFilter == filter
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) palette.accent.copy(alpha = 0.20f) else Color.White.copy(alpha = 0.05f))
                                .border(
                                    width = 1.dp,
                                    color = if (selected) palette.accent.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.14f),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    scope.launch { settingsManager.update { it.copy(priorityFilter = filter) } }
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = filter.displayName,
                                fontSize = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                color = palette.textPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) palette.accent else Color.Transparent)
                                    .border(1.5.dp, if (selected) palette.accent else Color.White.copy(alpha = 0.4f), CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Recent Notifications List (Synced Non-Destructively)
        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recent Notifications (${history.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    if (history.any { it.isClearable }) {
                        LiquidGlassChip(
                            label = "Clear All",
                            selected = false,
                            onClick = onClearAllDismissible,
                            accentColor = Color(0xFFF87171)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (history.isEmpty()) {
                    Text(
                        text = "No active notifications synced yet. Incoming WhatsApp, Instagram, Telegram, or Gmail notifications appear here while staying in Samsung's panel.",
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        history.take(8).forEach { notif ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.White.copy(alpha = 0.06f))
                                    .border(0.75.dp, Color(notif.accentColorHex).copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                    Text(
                                        text = "${notif.senderName} · ${notif.appName}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = palette.textPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = notif.messageBody,
                                        fontSize = 11.sp,
                                        color = palette.textSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (notif.isClearable) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFFEF4444).copy(alpha = 0.16f))
                                            .clickable { onDismissSingle(notif.key) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = "Remove",
                                            tint = Color(0xFFF87171),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
                LiquidGlassButton(
                    text = "Open Liquid Notification Center Overlay",
                    onClick = onOpenNotificationCenter,
                    primary = true,
                    icon = Icons.Rounded.Layers,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        item {
            Text(
                text = "Enabled Applications",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(installedApps, key = { it.packageName }) { app ->
            val isEnabled = settings.enabledAppPackages.contains(app.packageName)
            LiquidGlassCard(cornerRadius = 18.dp, accentColor = palette.accent) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = app.appName,
                            fontWeight = FontWeight.Medium,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = app.packageName,
                            fontSize = 11.sp,
                            color = palette.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    LiquidGlassSwitch(
                        checked = isEnabled,
                        onCheckedChange = { checked ->
                            scope.launch { settingsManager.toggleAppPackage(app.packageName, checked) }
                        }
                    )
                }
            }
        }
    }
}
