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
                title = "Privasi & Keamanan Notifikasi",
                subtitle = "Penanganan notifikasi Samsung One UI tanpa menghapus riwayat",
                onBack = onBack
            )
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text(
                    text = "Arsitektur Notifikasi Tanpa Hapus Paksa",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "NEXUS LIQUID tidak memodifikasi SystemUI Samsung secara ilegal dan tidak mengganggu Quick Settings. Seluruh pesan tetap terjaga di Pusat Notifikasi Liquid Glass maupun panel notifikasi Samsung Anda.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text(
                    text = "Data Notifikasi 100% di Perangkat",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Akses jaringan internet hanya digunakan untuk memeriksa dan mengunduh paket pembaruan APK Release resmi dari GitHub Releases. Seluruh isi notifikasi, foto pengirim, dan info pemutar musik tetap diproses secara lokal dan tidak pernah dikirim ke server mana pun.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                GlassSwitchRow(
                    title = "Sembunyikan Isi Notifikasi",
                    subtitle = "Samarkan isi pesan & pengirim di pop-up serta Pusat Notifikasi sampai aplikasi dibuka",
                    checked = settings.hideNotificationContent,
                    onCheckedChange = { v ->
                        scope.launch { settingsManager.update { it.copy(hideNotificationContent = v) } }
                    }
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text(
                    text = "Cegah Pop-up Ganda di Samsung One UI",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Agar notifikasi tetap ada di panel Samsung namun pop-up mengambang bawaan tidak muncul ganda:\n\n1. Aktifkan 'Matikan Pop-up Notifikasi Bawaan' di tab Notifikasi (atau berikan izin ADB opsional).\n2. Anda juga dapat membuka Pengaturan Notifikasi Samsung -> Gaya pop-up notifikasi untuk memilih gaya Ringkas/Mati per aplikasi tanpa mematikan riwayat panel.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "Buka Pengaturan Notifikasi Samsung",
                    onClick = { PermissionManager.openSamsungBriefPopupSettings(context) },
                    primary = false,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
