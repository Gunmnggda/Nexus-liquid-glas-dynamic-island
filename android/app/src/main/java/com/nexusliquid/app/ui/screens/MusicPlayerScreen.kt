package com.nexusliquid.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.media.MediaSessionManager
import com.nexusliquid.app.ui.components.LiquidGlassButton
import com.nexusliquid.app.ui.components.LiquidGlassCard
import com.nexusliquid.app.ui.components.LiquidGlassTopHeader
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import java.util.Locale

@Composable
fun MusicPlayerScreen(
    mediaSessionManager: MediaSessionManager,
    onBack: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val media by mediaSessionManager.mediaState.collectAsState()
    val progress = if (media.durationMs > 0) {
        (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 114.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        LiquidGlassTopHeader(
            title = "Pemutar Musik",
            subtitle = "Sinkronisasi langsung Spotify, YouTube Music & Galaxy Buds",
            onBack = onBack,
            trailing = {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.09f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                        .clickable {
                            mediaSessionManager.refresh()
                            val currentMedia = mediaSessionManager.mediaState.value
                            if (currentMedia.isActive) {
                                ActivityFeedbackManager.showSuccess(
                                    title = "Sesi Media Terhubung",
                                    message = "Memutar ${currentMedia.title} di ${currentMedia.appName}."
                                )
                            } else {
                                ActivityFeedbackManager.showFailure(
                                    title = "Sesi Media Tidak Ditemukan",
                                    message = "Putar lagu di aplikasi musik dan pastikan Akses Notifikasi aktif."
                                )
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Segarkan Sesi Media",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        )

        LiquidGlassCard(accentColor = palette.accent) {
            if (!media.isActive) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(palette.accent.copy(alpha = 0.16f))
                            .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Belum Ada Sesi Media Aktif",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Putar musik di Spotify, YouTube Music, atau Samsung Music. Pastikan Akses Notifikasi aktif agar MediaSessionManager terhubung otomatis.",
                        fontSize = 13.sp,
                        color = palette.textSecondary
                    )
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (media.albumArt != null) {
                        Image(
                            bitmap = media.albumArt!!.asImageBitmap(),
                            contentDescription = media.title,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(palette.accent.copy(alpha = 0.18f))
                                .border(1.dp, palette.accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = palette.accent)
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            text = media.artist,
                            fontSize = 13.sp,
                            color = palette.textSecondary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${media.appName} · ${media.audioOutputDevice}",
                                fontSize = 12.sp,
                                color = palette.accent
                            )
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                ) {
                    val r = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.14f),
                        size = size,
                        cornerRadius = r
                    )
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(palette.accent, Color.White)),
                        topLeft = Offset.Zero,
                        size = Size(size.width * progress, size.height),
                        cornerRadius = r
                    )
                }
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatMs(media.positionMs), fontSize = 11.sp, color = palette.textSecondary)
                    Text(formatMs(media.durationMs), fontSize = 11.sp, color = palette.textSecondary)
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable { mediaSessionManager.skipPrevious() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", tint = palette.textPrimary)
                    }
                    LiquidGlassButton(
                        text = if (media.isPlaying) "Jeda" else "Putar",
                        onClick = { mediaSessionManager.togglePlayPause() },
                        primary = true,
                        icon = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow
                    )
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.08f))
                            .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                            .clickable { mediaSessionManager.skipNext() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.SkipNext, "Berikutnya", tint = palette.textPrimary)
                    }
                }

                Spacer(Modifier.height(14.dp))
                LiquidGlassButton(
                    text = "Buka ${media.appName}",
                    onClick = {
                        mediaSessionManager.launchPlayerApp()
                        ActivityFeedbackManager.showInfo(
                            title = "Membuka Pemutar Musik",
                            message = "Beralih ke ${media.appName}..."
                        )
                    },
                    primary = false,
                    icon = Icons.AutoMirrored.Rounded.OpenInNew,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

private fun formatMs(ms: Long): String {
    val sec = (ms / 1000L).coerceAtLeast(0L)
    return String.format(Locale.US, "%02d:%02d", sec / 60, sec % 60)
}
