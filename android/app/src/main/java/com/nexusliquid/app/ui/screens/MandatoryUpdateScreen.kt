package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.BuildConfig
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import com.nexusliquid.app.update.DownloadProgressState
import com.nexusliquid.app.update.GitHubReleaseInfo
import java.util.Locale

@Composable
fun StartupUpdateCheckOverlay() {
    val palette = LocalLiquidGlassPalette.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        LiquidGlassCard(
            accentColor = palette.accent,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(palette.accent.copy(alpha = 0.18f))
                        .border(1.dp, palette.accent.copy(alpha = 0.55f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    text = "NEXUS LIQUID",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Memeriksa pembaruan versi terbaru di GitHub...",
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(18.dp))
                CircularProgressIndicator(
                    color = palette.accent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun MandatoryUpdateScreen(
    release: GitHubReleaseInfo,
    downloadState: DownloadProgressState,
    onRetryOrInstall: () -> Unit,
    onOpenInstallPermission: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val accent = when (downloadState) {
        is DownloadProgressState.Failed -> Color(0xFFF43F5E)
        is DownloadProgressState.ReadyToInstall -> Color(0xFF10B981)
        else -> palette.accent
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LiquidGlassCard(accentColor = accent) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(68.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accent.copy(alpha = 0.28f), palette.orbPrimary.copy(alpha = 0.22f))
                                )
                            )
                            .border(1.dp, accent.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = "Pembaruan Tersedia",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = "Pembaruan Wajib Tersedia",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Versi terbaru NEXUS LIQUID telah dirilis di GitHub. Pembaruan diunduh otomatis agar Anda selalu memakai versi terbaru sebelum masuk ke aplikasi.",
                        fontSize = 13.sp,
                        color = palette.textSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))

                    // Badge Perbandingan Versi
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(16.dp))
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Versi Saat Ini", fontSize = 11.sp, color = palette.textSecondary)
                            Text(
                                text = "v${BuildConfig.VERSION_NAME}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.textPrimary
                            )
                        }
                        Text("→", fontSize = 18.sp, color = accent, fontWeight = FontWeight.Bold)
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Versi Terbaru", fontSize = 11.sp, color = accent)
                            Text(
                                text = release.tagName,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Catatan Rilis
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black.copy(alpha = 0.25f))
                            .border(0.75.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Catatan Rilis (${release.apkFileName})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = release.notes,
                            fontSize = 12.sp,
                            color = palette.textSecondary
                        )
                    }

                    Spacer(Modifier.height(16.dp))

                    when (downloadState) {
                        is DownloadProgressState.Idle -> {
                            Text(
                                text = "Mempersiapkan pengunduhan otomatis...",
                                fontSize = 12.sp,
                                color = accent
                            )
                        }

                        is DownloadProgressState.Downloading -> {
                            val pct = downloadState.progressPercent.coerceIn(0, 100)
                            val dlMb = downloadState.downloadedBytes / (1024f * 1024f)
                            val totalMb = (downloadState.totalBytes.coerceAtLeast(1L)) / (1024f * 1024f)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Mengunduh APK Release...",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = String.format(Locale.US, "%d%% (%.1f / %.1f MB)", pct, dlMb, totalMb),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                            ) {
                                val r = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.14f),
                                    size = size,
                                    cornerRadius = r
                                )
                                drawRoundRect(
                                    brush = Brush.horizontalGradient(listOf(accent, Color.White)),
                                    topLeft = Offset.Zero,
                                    size = Size(size.width * (pct / 100f), size.height),
                                    cornerRadius = r
                                )
                            }
                        }

                        is DownloadProgressState.WaitingInstallPermission -> {
                            Text(
                                text = "Unduhan selesai! Aktifkan izin pemasangan dari sumber ini agar pembaruan dapat langsung dipasang.",
                                fontSize = 12.sp,
                                color = Color(0xFFFBBF24),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            LiquidGlassButton(
                                text = "Izinkan Instalasi Otomatis",
                                onClick = onOpenInstallPermission,
                                primary = true,
                                icon = Icons.Rounded.Security,
                                accentColor = Color(0xFFF59E0B),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        is DownloadProgressState.ReadyToInstall -> {
                            Text(
                                text = "Paket pembaruan siap dipasang. Konfirmasi dialog sistem Android untuk menyelesaikan pembaruan.",
                                fontSize = 12.sp,
                                color = Color(0xFF34D399),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            LiquidGlassButton(
                                text = "Pasang Pembaruan Sekarang",
                                onClick = onRetryOrInstall,
                                primary = true,
                                icon = Icons.Rounded.Download,
                                accentColor = Color(0xFF10B981),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        is DownloadProgressState.Failed -> {
                            Text(
                                text = "Gagal mengunduh: ${downloadState.errorMessage}",
                                fontSize = 12.sp,
                                color = Color(0xFFF87171),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(12.dp))
                            LiquidGlassButton(
                                text = "Coba Unduh Ulang",
                                onClick = onRetryOrInstall,
                                primary = true,
                                icon = Icons.Rounded.Refresh,
                                accentColor = Color(0xFFF43F5E),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
