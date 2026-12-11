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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationAnimStyle
import com.nexusliquid.app.model.NotificationPriorityFilter
import com.nexusliquid.app.permissions.PermissionManager
import com.nexusliquid.app.permissions.PermissionSnapshot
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

private val NOTIFICATION_TABS = listOf(
    "Anti Pop-up & Riwayat",
    "Aturan Pop-up",
    "Aplikasi"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotificationSettingsScreen(
    settings: IslandSettings,
    settingsManager: SettingsManager,
    permissionSnapshot: PermissionSnapshot,
    onOpenNotificationCenter: () -> Unit = { LiveActivityManager.openNotificationCenter() },
    onClearAllDismissible: () -> Unit = { LiveActivityManager.userClearAllDismissible() },
    onDismissSingle: (String) -> Unit = { key -> LiveActivityManager.userDismissFromNotificationCenter(key) },
    onBack: (() -> Unit)? = null
) {
    val palette = LocalLiquidGlassPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val history by LiveActivityManager.notificationHistory.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var adbCopied by remember { mutableStateOf(false) }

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

    val filteredApps = remember(installedApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) installedApps
        else installedApps.filter {
            it.appName.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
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
                title = "Notifikasi & Pusat Kaca",
                subtitle = "Panel notifikasi Samsung tetap aman tanpa modifikasi sistem ilegal",
                onBack = onBack
            )
        }

        // Clean Sub-Tab Selector
        item {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                NOTIFICATION_TABS.forEachIndexed { index, label ->
                    LiquidGlassChip(
                        label = label,
                        selected = selectedTab == index,
                        onClick = { selectedTab = index }
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // Pratinjau Kartu Notifikasi Liquid Glass
                item {
                    LiquidGlassNotificationPreviewCard(
                        appName = "WhatsApp",
                        senderName = "Raka Pratama",
                        messageBody = "Notifikasi baru tampil otomatis di Dynamic Island Liquid Glass dan tetap aman di panel Samsung.",
                        accentColor = Color(0xFF25D366),
                        isContentHidden = settings.hideNotificationContent
                    )
                }

                // Kontrol Pemblokir Pop-up Bawaan Samsung
                item {
                    val adbReady = permissionSnapshot.writeSecureSettingsGranted
                    val adbColor = if (adbReady) Color(0xFF10B981) else Color(0xFFF59E0B)

                    LiquidGlassCard(accentColor = adbColor) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pengganti Pop-up Bawaan",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(adbColor.copy(alpha = 0.18f))
                                    .border(0.75.dp, adbColor.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = if (adbReady) "Mode ADB Aktif" else "Mode Instan Aktif",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = adbColor
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = if (adbReady) {
                                "Izin sistem ADB aktif: pop-up mengambang bawaan Samsung dimatikan otomatis saat Dynamic Island menyala, sementara riwayat di panel tarik tetap utuh."
                            } else {
                                "Tanpa ADB, NEXUS LIQUID dapat mencegat banner mengambang aplikasi pesan saat Dynamic Island aktif dan menyimpannya ke Pusat Notifikasi Liquid Glass."
                            },
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        GlassSwitchRow(
                            title = "Matikan Pop-up Notifikasi Bawaan",
                            subtitle = "Cegah notifikasi ganda muncul di bawah Dynamic Island",
                            checked = settings.suppressSystemHeadsUp,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    settingsManager.update { it.copy(suppressSystemHeadsUp = checked) }
                                    ActivityFeedbackManager.showSuccess(
                                        title = if (checked) "Blokir Pop-up Aktif" else "Blokir Pop-up Nonaktif",
                                        message = if (checked) "Pop-up bawaan akan ditekan saat Dynamic Island menyala." else "Pop-up bawaan sistem diizinkan tampil."
                                    )
                                }
                            }
                        )
                        GlassSwitchRow(
                            title = "Ganti Pop-up Langsung Tanpa ADB",
                            subtitle = "Ambil alih banner masuk ke Island agar pop-up Samsung tidak menumpuk",
                            checked = settings.instantReplaceHeadsUpWithoutAdb,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    settingsManager.update { it.copy(instantReplaceHeadsUpWithoutAdb = checked) }
                                    ActivityFeedbackManager.showSuccess(
                                        title = if (checked) "Pengganti Instan Aktif" else "Pengganti Instan Nonaktif",
                                        message = if (checked) "Notifikasi masuk langsung dialihkan ke Liquid Glass Island." else "Mode pengalihan instan dimatikan."
                                    )
                                }
                            }
                        )
                        GlassSwitchRow(
                            title = "Perbesar Pop-up Island Otomatis",
                            subtitle = "Buka kartu notifikasi kaca secara halus setiap ada pesan masuk",
                            checked = settings.autoExpandNotificationPopup,
                            onCheckedChange = { checked ->
                                scope.launch {
                                    settingsManager.update { it.copy(autoExpandNotificationPopup = checked) }
                                    ActivityFeedbackManager.showInfo(
                                        title = if (checked) "Ekspansi Otomatis Aktif" else "Mode Kapsul Ringkas",
                                        message = if (checked) "Notifikasi baru otomatis melebar sebagai kartu Liquid Glass." else "Notifikasi baru tampil sebagai kapsul mini."
                                    )
                                }
                            }
                        )
                        Spacer(Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LiquidGlassButton(
                                text = if (adbCopied) "Perintah ADB Tersalin" else "Salin Perintah ADB",
                                onClick = {
                                    runCatching { PermissionManager.copyAdbCommand(context) }
                                        .onSuccess {
                                            adbCopied = true
                                            ActivityFeedbackManager.showSuccess(
                                                title = "Perintah ADB Disalin",
                                                message = "Jalankan via ADB atau LADB agar pop-up bawaan berhenti otomatis."
                                            )
                                        }
                                        .onFailure {
                                            ActivityFeedbackManager.showFailure(
                                                title = "Gagal Menyalin",
                                                message = "Tidak dapat menyalin perintah ADB ke papan klip."
                                            )
                                        }
                                },
                                primary = false,
                                icon = Icons.Rounded.ContentCopy,
                                accentColor = adbColor,
                                modifier = Modifier.weight(1f)
                            )
                            LiquidGlassButton(
                                text = "Atur Pop-up Samsung",
                                onClick = { PermissionManager.openSamsungBriefPopupSettings(context) },
                                primary = false,
                                icon = Icons.Rounded.Tune,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Daftar Notifikasi Terbaru (Non-Destruktif)
                item {
                    LiquidGlassCard(accentColor = palette.accent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Notifikasi Terbaru (${history.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            if (history.any { it.isClearable }) {
                                LiquidGlassChip(
                                    label = "Bersihkan Semua",
                                    selected = false,
                                    onClick = {
                                        onClearAllDismissible()
                                        ActivityFeedbackManager.showSuccess(
                                            title = "Riwayat Dibersihkan",
                                            message = "Semua notifikasi yang dapat dihapus telah dibersihkan."
                                        )
                                    },
                                    accentColor = Color(0xFFF87171)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (history.isEmpty()) {
                            Text(
                                text = "Belum ada notifikasi aktif yang tersinkron. Pesan dari WhatsApp, Instagram, Telegram, atau Gmail akan tampil di sini tanpa menghapus riwayat Samsung.",
                                fontSize = 12.sp,
                                color = palette.textSecondary
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                history.take(10).forEach { notif ->
                                    val titleLine = if (settings.hideNotificationContent) {
                                        notif.appName
                                    } else {
                                        "${notif.senderName} · ${notif.appName}"
                                    }
                                    val bodyLine = if (settings.hideNotificationContent) {
                                        "Isi pesan disembunyikan (Mode Privasi)"
                                    } else {
                                        notif.messageBody
                                    }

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
                                                text = titleLine,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = palette.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = bodyLine,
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
                                                    .clickable {
                                                        onDismissSingle(notif.key)
                                                        ActivityFeedbackManager.showInfo(
                                                            title = "Notifikasi Dihapus",
                                                            message = "Notifikasi ${notif.appName} dibersihkan dari Pusat Kaca."
                                                        )
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "Hapus",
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
                            text = "Buka Pusat Notifikasi Liquid Glass",
                            onClick = onOpenNotificationCenter,
                            primary = true,
                            icon = Icons.Rounded.Layers,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            1 -> {
                // Aturan Pop-up & Animasi
                item {
                    LiquidGlassCard(accentColor = palette.accent) {
                        GlassSliderControl(
                            label = "Durasi Tampil Pop-up",
                            valueText = "${settings.notificationDurationSec.toInt()} detik",
                            value = settings.notificationDurationSec,
                            valueRange = 2f..12f,
                            onValueChange = { v ->
                                scope.launch { settingsManager.update { it.copy(notificationDurationSec = v) } }
                            }
                        )
                        GlassSwitchRow(
                            title = "Spanduk Pratinjau Notifikasi",
                            subtitle = "Tampilkan notifikasi Liquid Glass saat ada pesan baru masuk",
                            checked = settings.showNotificationPreview,
                            onCheckedChange = { checked ->
                                scope.launch { settingsManager.update { it.copy(showNotificationPreview = checked) } }
                            }
                        )
                        GlassSwitchRow(
                            title = "Sembunyikan Isi Pesan",
                            subtitle = "Hanya tampilkan nama aplikasi hingga Island disentuh",
                            checked = settings.hideNotificationContent,
                            onCheckedChange = { checked ->
                                scope.launch { settingsManager.update { it.copy(hideNotificationContent = checked) } }
                            }
                        )
                        GlassSwitchRow(
                            title = "Mode Ringkas Ikon Saja",
                            subtitle = "Hanya tampilkan ikon aplikasi pada kapsul mini Dynamic Island",
                            checked = settings.iconOnlyMode,
                            onCheckedChange = { checked ->
                                scope.launch { settingsManager.update { it.copy(iconOnlyMode = checked) } }
                            }
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Gaya Animasi Pop-up", fontSize = 12.sp, color = palette.textSecondary)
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

                // Filter Prioritas
                item {
                    LiquidGlassCard(accentColor = palette.accent) {
                        Text(
                            text = "Filter Prioritas Notifikasi",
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
            }

            2 -> {
                // Kolom Pencarian Aplikasi
                item {
                    LiquidGlassCard(cornerRadius = 18.dp, accentColor = palette.accent) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Cari Aplikasi",
                                tint = palette.accent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(10.dp))
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Cari aplikasi atau nama paket...",
                                        color = palette.textSecondary,
                                        fontSize = 14.sp
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = TextStyle(
                                        color = palette.textPrimary,
                                        fontSize = 14.sp
                                    ),
                                    cursorBrush = SolidColor(palette.accent),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Hapus Pencarian",
                                    tint = palette.textSecondary,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${settings.enabledAppPackages.size} aplikasi aktif di Dynamic Island",
                            fontSize = 11.sp,
                            color = palette.textSecondary
                        )
                    }
                }

                items(filteredApps, key = { it.packageName }) { app ->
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
    }
}
