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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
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
    var adbCopied by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            LiquidGlassTopHeader(
                title = "Panduan Izin",
                subtitle = "Izin minimal — tanpa Layanan Aksesibilitas atau Root",
                onBack = onBack
            )
        }

        item {
            PermissionActionCard(
                title = "1. Tampil di Atas Aplikasi Lain",
                granted = permissionSnapshot.overlayGranted,
                statusText = if (permissionSnapshot.overlayGranted) "Aktif" else "Wajib",
                description = "Diperlukan untuk menampilkan kapsul Dynamic Island Liquid Glass di atas bilah status One UI dan aplikasi lain.",
                buttonLabel = if (permissionSnapshot.overlayGranted) "Aktif — Periksa Izin" else "Aktifkan Izin Overlay",
                onClick = { PermissionManager.openOverlaySettings(context) }
            )
        }

        item {
            PermissionActionCard(
                title = "2. Akses Notifikasi",
                granted = permissionSnapshot.notificationAccessGranted,
                statusText = if (permissionSnapshot.notificationAccessGranted) "Aktif" else "Wajib",
                description = "Diperlukan agar NotificationListenerService dan MediaSessionManager dapat membaca notifikasi & musik secara lokal.",
                buttonLabel = if (permissionSnapshot.notificationAccessGranted) "Aktif — Periksa Izin" else "Aktifkan Akses Notifikasi",
                onClick = { PermissionManager.openNotificationListenerSettings(context) }
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            item {
                PermissionActionCard(
                    title = "3. Notifikasi Layanan Latar (Android 13+)",
                    granted = permissionSnapshot.postNotificationsGranted,
                    statusText = if (permissionSnapshot.postNotificationsGranted) "Aktif" else "Wajib",
                    description = "Menjaga layanan Foreground Dynamic Island tetap stabil sesuai aturan Android 13 ke atas.",
                    buttonLabel = if (permissionSnapshot.postNotificationsGranted) "Diizinkan" else "Izinkan Notifikasi",
                    onClick = onRequestPostNotifications
                )
            }
        }

        item {
            PermissionActionCard(
                title = "4. Baterai Tanpa Pembatasan One UI (Disarankan)",
                granted = permissionSnapshot.batteryOptimizationIgnored,
                statusText = if (permissionSnapshot.batteryOptimizationIgnored) "Optimal" else "Disarankan",
                description = "Mencegah Samsung Device Care menidurkan layanan NEXUS LIQUID agar pop-up notifikasi dan musik langsung merespons.",
                buttonLabel = if (permissionSnapshot.batteryOptimizationIgnored) "Tidak Dibatasi" else "Atur Tanpa Pembatasan",
                onClick = { PermissionManager.openBatteryOptimizationSettings(context) }
            )
        }

        item {
            val adbGranted = permissionSnapshot.writeSecureSettingsGranted
            val adbColor = if (adbGranted) Color(0xFF10B981) else Color(0xFF38BDF8)
            val palette = LocalLiquidGlassPalette.current

            LiquidGlassCard(accentColor = adbColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "5. Blokir Pop-up Bawaan Sistem (ADB Opsional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = if (adbGranted) "Aktif" else "Opsional",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = adbColor
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Izin WRITE_SECURE_SETTINGS memungkinkan NEXUS LIQUID mematikan banner mengambang bawaan Samsung secara otomatis tanpa menghilangkan riwayat di panel tarik.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = PermissionManager.ADB_HEADS_UP_COMMAND,
                    fontSize = 11.sp,
                    color = adbColor
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LiquidGlassButton(
                        text = if (adbCopied) "Perintah Tersalin" else "Salin Perintah ADB",
                        onClick = {
                            runCatching { PermissionManager.copyAdbCommand(context) }
                                .onSuccess {
                                    adbCopied = true
                                    ActivityFeedbackManager.showSuccess(
                                        title = "Perintah ADB Disalin",
                                        message = "Tempel di terminal komputer atau LADB untuk mengaktifkan blokir pop-up sistem."
                                    )
                                }
                                .onFailure {
                                    ActivityFeedbackManager.showFailure(
                                        title = "Gagal Menyalin Perintah",
                                        message = "Tidak dapat mengakses papan klip perangkat."
                                    )
                                }
                        },
                        primary = !adbGranted,
                        icon = Icons.Rounded.ContentCopy,
                        accentColor = adbColor,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = "Notifikasi Samsung",
                        onClick = { PermissionManager.openSamsungBriefPopupSettings(context) },
                        primary = false,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            PermissionActionCard(
                title = "6. Kontrol Kecerahan Layar (Opsional)",
                granted = permissionSnapshot.writeSettingsGranted,
                statusText = if (permissionSnapshot.writeSettingsGranted) "Aktif" else "Opsional",
                description = "Mengizinkan penggeser kecerahan di Panel Cepat NEXUS Dynamic Island mengatur tingkat terang layar Samsung secara langsung.",
                buttonLabel = if (permissionSnapshot.writeSettingsGranted) "Diizinkan — Ubah Pengaturan" else "Izinkan Ubah Kecerahan",
                onClick = { PermissionManager.openWriteSettings(context) }
            )
        }
    }
}

@Composable
private fun PermissionActionCard(
    title: String,
    granted: Boolean,
    statusText: String,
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
                text = statusText,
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
