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
                title = "Tentang & One UI Samsung",
                subtitle = "Arsitektur native Kotlin & Jetpack Compose",
                onBack = onBack
            )
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("NEXUS LIQUID · v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Dynamic Island Liquid Glass berbasis Kotlin & Jetpack Compose yang dirancang khusus untuk Samsung Galaxy seri A dan seri S dengan One UI (Android 8.0 Oreo hingga Android 15).",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Optimasi Samsung One UI", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Celah Kamera Punch-Hole Otomatis: Menyesuaikan posisi kapsul di sekitar kamera depan tengah Infinity-O agar ikon dan teks tetap terbaca rapi.\n" +
                        "• Batas Sentuh Aman: Overlay berada tepat di zona bilah status atas dengan FLAG_NOT_FOCUSABLE & FLAG_NOT_TOUCH_MODAL sehingga navigasi dan keyboard tidak pernah terganggu.\n" +
                        "• Blur Kaca Buram Adaptif: Menggunakan RenderEffect pada Android 12+ (One UI 4+) serta gradasi halus yang ringan pada Android 8–11.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }

        item {
            LiquidGlassCard(accentColor = palette.accent) {
                Text("Batasan Platform Android", style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "• Pusat Notifikasi Tanpa Hapus Riwayat: NEXUS LIQUID membaca notifikasi melalui NotificationListenerService resmi dan menampilkannya di Pusat Notifikasi Liquid Glass tanpa mengubah SystemUI atau Quick Settings.\n" +
                        "• Hentikan Rekam Layar: Pada beberapa versi One UI yang tidak menyediakan tombol aksi PendingIntent, Dynamic Island menampilkan timer aktif dan mengarahkan Anda ke Quick Panel untuk menghentikan rekaman.",
                    fontSize = 13.sp,
                    color = palette.textSecondary
                )
            }
        }
    }
}
