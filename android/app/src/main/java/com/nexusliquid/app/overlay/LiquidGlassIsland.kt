package com.nexusliquid.app.overlay

import android.app.PendingIntent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.model.ActiveIslandMode
import com.nexusliquid.app.model.DesignPreset
import com.nexusliquid.app.model.ExpandAnimationStyle
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationItem
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiquidGlassOverlayHost(
    settings: IslandSettings,
    activeMode: ActiveIslandMode,
    notificationHistory: List<NotificationItem>,
    isExpanded: Boolean,
    isNotificationCenterOpen: Boolean,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onCloseNotificationCenter: () -> Unit,
    onDismissSingleNotification: (String) -> Unit,
    onClearAllDismissible: () -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onLaunchMediaApp: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onStopTimer: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LiquidGlassIslandOverlay(
            settings = settings,
            activeMode = activeMode,
            notificationCount = notificationHistory.size,
            isExpanded = isExpanded,
            onToggleExpand = onToggleExpand,
            onCollapse = onCollapse,
            onHidePopupOnly = onHidePopupOnly,
            onOpenNotificationCenter = onOpenNotificationCenter,
            onPlayPause = onPlayPause,
            onNextTrack = onNextTrack,
            onPrevTrack = onPrevTrack,
            onLaunchMediaApp = onLaunchMediaApp,
            onToggleTimerPause = onToggleTimerPause,
            onStopTimer = onStopTimer,
            onToggleStopwatch = onToggleStopwatch,
            onResetStopwatch = onResetStopwatch
        )

        AnimatedVisibility(
            visible = isNotificationCenterOpen,
            enter = fadeIn(tween(settings.fadeDurationMs.coerceIn(80, 400))) +
                scaleIn(initialScale = 0.94f, animationSpec = spring(dampingRatio = settings.springDamping.coerceIn(0.45f, 0.95f))),
            exit = fadeOut(tween((settings.fadeDurationMs * 0.8f).toInt().coerceAtLeast(80))) +
                scaleOut(targetScale = 0.94f)
        ) {
            LiquidGlassNotificationCenter(
                settings = settings,
                notifications = notificationHistory,
                onClose = onCloseNotificationCenter,
                onDismissSingle = onDismissSingleNotification,
                onClearAllDismissible = onClearAllDismissible
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LiquidGlassIslandOverlay(
    settings: IslandSettings,
    activeMode: ActiveIslandMode,
    notificationCount: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onLaunchMediaApp: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onStopTimer: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit
) {
    val accentColor = resolveModeAccentColor(activeMode, settings)
    val baseSpeed = if (isExpanded) settings.animationSpeedMultiplier else settings.collapseSpeedMultiplier
    val speedScale = (baseSpeed * settings.animationIntensity).coerceIn(0.5f, 2.2f)
    val springStiffness = Spring.StiffnessMedium * speedScale
    val dampingRatio = settings.springDamping.coerceIn(0.45f, 0.95f)

    val targetWidth = when {
        isExpanded -> settings.expandedWidthDp.coerceIn(280f, 380f).dp
        activeMode is ActiveIslandMode.NotificationAlert -> (settings.capsuleWidthDp + 68f).dp
        activeMode !is ActiveIslandMode.Idle -> (settings.capsuleWidthDp + 34f).dp
        else -> settings.capsuleWidthDp.dp
    }

    val targetHeight = when {
        isExpanded -> when (activeMode) {
            is ActiveIslandMode.MediaPlayback -> (settings.expandedHeightDp + 34f).coerceAtLeast(172f).dp
            is ActiveIslandMode.NotificationAlert -> if (activeMode.item.actions.isNotEmpty()) (settings.expandedHeightDp + 18f).dp else settings.expandedHeightDp.dp
            else -> (settings.expandedHeightDp - 24f).coerceAtLeast(108f).dp
        }
        else -> settings.capsuleHeightDp.dp
    }

    val sizeAnimSpecDp: FiniteAnimationSpec<Dp> = when (settings.expandStyle) {
        ExpandAnimationStyle.SPRING -> spring<Dp>(dampingRatio = dampingRatio, stiffness = springStiffness)
        ExpandAnimationStyle.SMOOTH_EASE -> tween<Dp>((260 / speedScale).toInt().coerceAtLeast(100), easing = FastOutSlowInEasing)
        ExpandAnimationStyle.SNAPPY -> spring<Dp>(dampingRatio = 0.88f, stiffness = Spring.StiffnessHigh * speedScale)
    }

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = sizeAnimSpecDp, label = "islandWidth")
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = sizeAnimSpecDp, label = "islandHeight")
    val animatedRadius by animateDpAsState(
        targetValue = if (isExpanded) (settings.cornerRadiusDp + 6f).dp else settings.cornerRadiusDp.dp,
        animationSpec = sizeAnimSpecDp,
        label = "islandRadius"
    )

    var dragOffset by remember { mutableFloatStateOf(0f) }

    val effectiveAlpha = (settings.backgroundAlpha * settings.transparency).coerceIn(0.32f, 0.96f)
    val baseSurfaceColor = when (settings.designPreset) {
        DesignPreset.IOS_INSPIRED -> Color(0xFF050608)
        DesignPreset.ULTRA_MINIMAL -> Color(0xFF090B10)
        else -> Color(settings.backgroundColorHex)
    }.copy(alpha = effectiveAlpha)

    val contentColor = Color(0xFFF8FAFC)

    val glassShape = RoundedCornerShape(animatedRadius)
    val borderColor = Color(settings.borderColorHex)
    val borderAlpha = (settings.borderAlpha * settings.borderIntensity.coerceIn(0.25f, 1.25f)).coerceIn(0.08f, 0.96f)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = (borderAlpha + 0.12f).coerceAtMost(0.95f)),
            accentColor.copy(alpha = (borderAlpha + 0.14f).coerceAtMost(0.95f)),
            borderColor.copy(alpha = borderAlpha * 0.72f)
        )
    )

    val activeBlurRadius = if (isExpanded) {
        (settings.expandedBlurDp * settings.frostedStrength).coerceIn(0f, 36f)
    } else {
        (settings.miniBlurDp * settings.frostedStrength).coerceIn(0f, 36f)
    }

    val glassBlurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && activeBlurRadius > 2f) {
        Modifier.graphicsLayer {
            renderEffect = RenderEffect.createBlurEffect(activeBlurRadius, activeBlurRadius, Shader.TileMode.CLAMP)
                .asComposeRenderEffect()
        }
    } else {
        Modifier
    }

    val glowAlpha = (settings.glowIntensity * 0.65f).coerceIn(0.05f, 0.75f)
    Box(
        modifier = Modifier
            .width(animatedWidth)
            .height(animatedHeight)
            .shadow(
                elevation = if (isExpanded) (14f + 10f * settings.glowIntensity).dp else (8f + 6f * settings.glowIntensity).dp,
                shape = glassShape,
                ambientColor = accentColor.copy(alpha = glowAlpha),
                spotColor = accentColor.copy(alpha = glowAlpha)
            )
            .clip(glassShape)
            .border(width = 1.dp, brush = borderBrush, shape = glassShape)
            .pointerInput(isExpanded, activeMode) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffset < -34f) {
                            if (activeMode is ActiveIslandMode.NotificationAlert) {
                                onHidePopupOnly()
                            } else {
                                onCollapse()
                            }
                        } else if (dragOffset > 38f) {
                            onOpenNotificationCenter()
                        }
                        dragOffset = 0f
                    },
                    onVerticalDrag = { _, dragAmount ->
                        dragOffset += dragAmount
                    }
                )
            }
            .combinedClickable(
                onClick = { onToggleExpand() },
                onDoubleClick = {
                    when (activeMode) {
                        is ActiveIslandMode.NotificationAlert -> {
                            launchPendingIntentSafe(activeMode.item.contentIntent)
                            onCollapse()
                        }
                        is ActiveIslandMode.MediaPlayback -> onLaunchMediaApp()
                        else -> onOpenNotificationCenter()
                    }
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(glassBlurModifier)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            baseSurfaceColor,
                            accentColor.copy(alpha = 0.16f * settings.glassStrength)
                        )
                    )
                )
                .drawBehind {
                    val r = animatedRadius.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.16f * settings.glassStrength.coerceIn(0.25f, 1f)),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.65f, size.height * 0.7f)
                        ),
                        cornerRadius = CornerRadius(r, r)
                    )
                }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isExpanded) 16.dp else 12.dp, vertical = if (isExpanded) 12.dp else 6.dp),
            contentAlignment = Alignment.Center
        ) {
            AnimatedContent(
                targetState = isExpanded,
                transitionSpec = {
                    fadeIn(tween((settings.fadeDurationMs / speedScale).toInt().coerceAtLeast(80))) togetherWith
                        fadeOut(tween(((settings.fadeDurationMs * 0.75f) / speedScale).toInt().coerceAtLeast(60)))
                },
                label = "islandExpandedSwitch"
            ) { expanded ->
                if (!expanded) {
                    MiniCapsuleContent(
                        activeMode = activeMode,
                        notificationCount = notificationCount,
                        settings = settings,
                        accentColor = accentColor,
                        contentColor = contentColor
                    )
                } else {
                    ExpandedLiquidPanel(
                        activeMode = activeMode,
                        notificationCount = notificationCount,
                        accentColor = accentColor,
                        contentColor = contentColor,
                        onCollapse = onCollapse,
                        onHidePopupOnly = onHidePopupOnly,
                        onOpenNotificationCenter = onOpenNotificationCenter,
                        onOpenNotification = {
                            if (activeMode is ActiveIslandMode.NotificationAlert) {
                                launchPendingIntentSafe(activeMode.item.contentIntent)
                                onCollapse()
                            }
                        },
                        onPlayPause = onPlayPause,
                        onNextTrack = onNextTrack,
                        onPrevTrack = onPrevTrack,
                        onLaunchMediaApp = onLaunchMediaApp,
                        onToggleTimerPause = onToggleTimerPause,
                        onStopTimer = onStopTimer,
                        onToggleStopwatch = onToggleStopwatch,
                        onResetStopwatch = onResetStopwatch
                    )
                }
            }
        }
    }
}

@Composable
private fun MiniCapsuleContent(
    activeMode: ActiveIslandMode,
    notificationCount: Int,
    settings: IslandSettings,
    accentColor: Color,
    contentColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (activeMode) {
            is ActiveIslandMode.NotificationAlert -> {
                val item = activeMode.item
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    val avatar = item.senderAvatarBitmap ?: item.appIconBitmap
                    if (avatar != null) {
                        Image(
                            bitmap = avatar.asImageBitmap(),
                            contentDescription = item.appName,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = item.appName,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (!settings.iconOnlyMode) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.senderName,
                            color = contentColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(accentColor)
                )
            }

            is ActiveIslandMode.MediaPlayback -> {
                val media = activeMode.media
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (media.albumArt != null) {
                        Image(
                            bitmap = media.albumArt.asImageBitmap(),
                            contentDescription = media.title,
                            modifier = Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(6.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = media.title,
                        color = contentColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(8.dp))
                EqualizerBars(isPlaying = media.isPlaying, color = accentColor)
            }

            is ActiveIslandMode.ScreenRecording -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FiberManualRecord,
                        contentDescription = "Recording",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "REC",
                        color = contentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    text = formatSeconds(activeMode.recording.elapsedSeconds),
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            is ActiveIslandMode.TimerLive -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activeMode.timer.isFinished) "Done" else activeMode.timer.label,
                        color = contentColor,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                Text(
                    text = formatSeconds(activeMode.timer.remainingSeconds),
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.StopwatchLive -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Stopwatch",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Stopwatch",
                        color = contentColor,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = formatMillis(activeMode.stopwatch.elapsedMillis),
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.BatteryAlert -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Battery",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (activeMode.battery.isCharging) "Charging" else "Battery",
                        color = contentColor,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "${activeMode.battery.levelPercent}%",
                    color = Color(0xFF4ADE80),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.AudioIndicator -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Audio",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = activeMode.audio.modeLabel,
                        color = contentColor,
                        fontSize = 11.sp,
                        maxLines = 1
                    )
                }
                EqualizerBars(isPlaying = true, color = accentColor)
            }

            ActiveIslandMode.Idle -> {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.65f))
                        .border(0.75.dp, accentColor.copy(alpha = 0.45f), CircleShape)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (notificationCount > 0) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Notifications",
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$notificationCount",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    } else {
                        Text(
                            text = "NEXUS",
                            color = contentColor.copy(alpha = 0.72f),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.2.sp
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandedLiquidPanel(
    activeMode: ActiveIslandMode,
    notificationCount: Int,
    accentColor: Color,
    contentColor: Color,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onOpenNotificationCenter: () -> Unit,
    onOpenNotification: () -> Unit,
    onPlayPause: () -> Unit,
    onNextTrack: () -> Unit,
    onPrevTrack: () -> Unit,
    onLaunchMediaApp: () -> Unit,
    onToggleTimerPause: () -> Unit,
    onStopTimer: () -> Unit,
    onToggleStopwatch: () -> Unit,
    onResetStopwatch: () -> Unit
) {
    when (activeMode) {
        is ActiveIslandMode.NotificationAlert -> {
            val item = activeMode.item
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val avatar = item.senderAvatarBitmap ?: item.appIconBitmap
                    if (avatar != null) {
                        Image(
                            bitmap = avatar.asImageBitmap(),
                            contentDescription = item.appName,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.senderName,
                            color = contentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${item.appName} · ${formatTimestamp(item.timestampMs)}",
                            color = accentColor,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    IconButton(onClick = onOpenNotificationCenter, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Open Notification Center",
                            tint = accentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(onClick = onHidePopupOnly, modifier = Modifier.size(30.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Hide Pop-up",
                            tint = contentColor.copy(alpha = 0.7f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = if (activeMode.item.isSensitive) {
                        activeMode.item.messageBody
                    } else {
                        activeMode.item.messageBody
                    },
                    color = contentColor.copy(alpha = 0.88f),
                    fontSize = 13.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    item.actions.forEach { action ->
                        Text(
                            text = action.title,
                            color = contentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(contentColor.copy(alpha = 0.12f))
                                .clickable {
                                    launchPendingIntentSafe(action.actionIntent)
                                    onHidePopupOnly()
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "Open ${item.appName}",
                        color = accentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(accentColor.copy(alpha = 0.15f))
                            .clickable { onOpenNotification() }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        is ActiveIslandMode.MediaPlayback -> {
            val media = activeMode.media
            val progress = if (media.durationMs > 0) {
                (media.positionMs.toFloat() / media.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onLaunchMediaApp() },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (media.albumArt != null) {
                        Image(
                            bitmap = media.albumArt.asImageBitmap(),
                            contentDescription = media.title,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, null, tint = accentColor)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = media.title,
                            color = contentColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = media.artist,
                            color = contentColor.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Headphones,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = media.audioOutputDevice,
                                color = accentColor,
                                fontSize = 10.sp,
                                maxLines = 1
                            )
                        }
                    }
                    EqualizerBars(isPlaying = media.isPlaying, color = accentColor)
                }

                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accentColor,
                    trackColor = contentColor.copy(alpha = 0.16f)
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(formatMillisShort(media.positionMs), color = contentColor.copy(alpha = 0.65f), fontSize = 10.sp)
                    Text(formatMillisShort(media.durationMs), color = contentColor.copy(alpha = 0.65f), fontSize = 10.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onPrevTrack) {
                        Icon(Icons.Rounded.SkipPrevious, "Previous", tint = contentColor)
                    }
                    IconButton(onClick = onPlayPause) {
                        Icon(
                            imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or Pause",
                            tint = contentColor,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    IconButton(onClick = onNextTrack) {
                        Icon(Icons.Rounded.SkipNext, "Next", tint = contentColor)
                    }
                    IconButton(onClick = onOpenNotificationCenter) {
                        Icon(Icons.Rounded.Notifications, "Notification Center", tint = accentColor)
                    }
                }
            }
        }

        is ActiveIslandMode.ScreenRecording -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.FiberManualRecord,
                        contentDescription = null,
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Screen Recording", color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(formatSeconds(activeMode.recording.elapsedSeconds), color = Color(0xFFFCA5A5), fontSize = 12.sp)
                    }
                }
                if (activeMode.recording.canStopProgrammatically && activeMode.recording.stopIntent != null) {
                    IconButton(onClick = {
                        launchPendingIntentSafe(activeMode.recording.stopIntent)
                        onCollapse()
                    }) {
                        Icon(Icons.Rounded.Stop, "Stop Recording", tint = Color(0xFFEF4444))
                    }
                } else {
                    Text(
                        text = "Use Quick Panel to stop",
                        color = contentColor.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
            }
        }

        is ActiveIslandMode.TimerLive -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (activeMode.timer.isFinished) "Timer Finished" else activeMode.timer.label,
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = formatSeconds(activeMode.timer.remainingSeconds),
                        color = Color(0xFFFBBF24),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    if (!activeMode.timer.isFinished) {
                        IconButton(onClick = onToggleTimerPause) {
                            Icon(
                                imageVector = if (activeMode.timer.isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                                contentDescription = "Pause/Resume",
                                tint = contentColor
                            )
                        }
                    }
                    IconButton(onClick = onStopTimer) {
                        Icon(Icons.Rounded.Stop, "Stop Timer", tint = Color(0xFFEF4444))
                    }
                }
            }
        }

        is ActiveIslandMode.StopwatchLive -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Stopwatch", color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text(
                        text = formatMillis(activeMode.stopwatch.elapsedMillis),
                        color = accentColor,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row {
                    IconButton(onClick = onToggleStopwatch) {
                        Icon(
                            imageVector = if (activeMode.stopwatch.isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Pause/Resume",
                            tint = contentColor
                        )
                    }
                    IconButton(onClick = onResetStopwatch) {
                        Icon(Icons.Rounded.Stop, "Reset", tint = Color(0xFFEF4444))
                    }
                }
            }
        }

        else -> {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("NEXUS LIQUID", color = contentColor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (notificationCount > 0) "$notificationCount notifications in Samsung panel" else "Swipe down for Notification Center",
                        color = contentColor.copy(alpha = 0.65f),
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = "Center ($notificationCount)",
                    color = accentColor,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(accentColor.copy(alpha = 0.16f))
                        .clickable { onOpenNotificationCenter() }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                )
                Spacer(Modifier.width(4.dp))
                IconButton(onClick = onCollapse, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, "Collapse", tint = contentColor)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LiquidGlassNotificationCenter(
    settings: IslandSettings,
    notifications: List<NotificationItem>,
    onClose: () -> Unit,
    onDismissSingle: (String) -> Unit,
    onClearAllDismissible: () -> Unit
) {
    val accentColor = Color(settings.glowColorHex)
    val effectiveAlpha = (settings.backgroundAlpha * settings.transparency).coerceIn(0.56f, 0.94f)
    val surfaceColor = Color(settings.backgroundColorHex).copy(alpha = effectiveAlpha)
    val contentColor = Color(0xFFF8FAFC)
    val mutedColor = Color(0xFF94A3B8)
    val borderColor = Color(settings.borderColorHex)
    val borderAlpha = (settings.borderAlpha * settings.borderIntensity.coerceIn(0.25f, 1.25f)).coerceIn(0.18f, 0.92f)

    val cornerDp = (settings.cornerRadiusDp + 4f).dp
    val panelShape = RoundedCornerShape(cornerDp)
    val grouped = remember(notifications) {
        notifications.groupBy { it.packageName }
    }
    val hasClearable = remember(notifications) { notifications.any { it.isClearable } }

    Box(
        modifier = Modifier
            .width(settings.expandedWidthDp.coerceIn(320f, 380f).dp)
            .heightIn(min = 180.dp, max = 460.dp)
            .shadow(
                elevation = (16f + 8f * settings.glowIntensity).dp,
                shape = panelShape,
                ambientColor = accentColor.copy(alpha = 0.35f * settings.glowIntensity),
                spotColor = accentColor.copy(alpha = 0.35f * settings.glowIntensity)
            )
            .clip(panelShape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        surfaceColor,
                        accentColor.copy(alpha = 0.12f * settings.glassStrength)
                    )
                )
            )
            .drawBehind {
                val r = cornerDp.toPx()
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.12f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.65f, size.height * 0.45f)
                    ),
                    cornerRadius = CornerRadius(r, r)
                )
            }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = (borderAlpha + 0.12f).coerceAtMost(0.95f)),
                        accentColor.copy(alpha = borderAlpha),
                        borderColor.copy(alpha = borderAlpha * 0.65f)
                    )
                ),
                panelShape
            )
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Liquid Glass Notification Center",
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${notifications.size} active · Synced with Samsung panel",
                        color = mutedColor,
                        fontSize = 11.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasClearable) {
                        IconButton(onClick = onClearAllDismissible, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ClearAll,
                                contentDescription = "Clear dismissible notifications",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close Notification Center",
                            tint = contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            if (grouped.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active notifications",
                        color = mutedColor,
                        fontSize = 13.sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    grouped.forEach { (_, appItems) ->
                        val first = appItems.first()
                        val appAccent = Color(first.accentColorHex)

                        item(key = "group-${first.packageName}") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(contentColor.copy(alpha = 0.06f))
                                    .border(0.75.dp, appAccent.copy(alpha = 0.25f), RoundedCornerShape(18.dp))
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // App Group Header
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (first.appIconBitmap != null) {
                                            Image(
                                                bitmap = first.appIconBitmap.asImageBitmap(),
                                                contentDescription = first.appName,
                                                modifier = Modifier
                                                    .size(20.dp)
                                                    .clip(CircleShape),
                                                contentScale = ContentScale.Crop
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Text(
                                            text = first.appName,
                                            color = appAccent,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Text(
                                        text = "${appItems.size}",
                                        color = mutedColor,
                                        fontSize = 11.sp
                                    )
                                }

                                // Individual Notification Cards inside App Group
                                appItems.forEach { item ->
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(contentColor.copy(alpha = 0.05f))
                                            .padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = item.senderName,
                                                color = contentColor,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = formatTimestamp(item.timestampMs),
                                                color = mutedColor,
                                                fontSize = 10.sp
                                            )
                                        }
                                        Text(
                                            text = item.messageBody,
                                            color = contentColor.copy(alpha = 0.82f),
                                            fontSize = 12.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            item.actions.forEach { action ->
                                                Text(
                                                    text = action.title,
                                                    color = contentColor,
                                                    fontSize = 10.sp,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(contentColor.copy(alpha = 0.1f))
                                                        .clickable {
                                                            launchPendingIntentSafe(action.actionIntent)
                                                            onClose()
                                                        }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(appAccent.copy(alpha = 0.15f))
                                                    .clickable {
                                                        launchPendingIntentSafe(item.contentIntent)
                                                        onClose()
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                                    contentDescription = "Open",
                                                    tint = appAccent,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("Open", color = appAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            if (item.isClearable) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color(0xFFEF4444).copy(alpha = 0.12f))
                                                        .clickable { onDismissSingle(item.key) }
                                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.DeleteOutline,
                                                        contentDescription = "Remove",
                                                        tint = Color(0xFFF87171),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(Modifier.width(3.dp))
                                                    Text("Remove", color = Color(0xFFF87171), fontSize = 10.sp)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EqualizerBars(isPlaying: Boolean, color: Color) {
    val transition = rememberInfiniteTransition(label = "eqTransition")
    val bar1 by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(340, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(510, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "b3"
    )

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(14.dp)
    ) {
        listOf(bar1, bar2, bar3).forEach { fraction ->
            val h = if (isPlaying) (14f * fraction).dp else 4.dp
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(h)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

private fun resolveModeAccentColor(mode: ActiveIslandMode, settings: IslandSettings): Color {
    if (!settings.adaptiveGlowFromApp) return Color(settings.glowColorHex)
    return when (mode) {
        is ActiveIslandMode.NotificationAlert -> Color(mode.item.accentColorHex)
        is ActiveIslandMode.MediaPlayback -> Color(mode.media.accentColorHex)
        is ActiveIslandMode.ScreenRecording -> Color(0xFFEF4444)
        is ActiveIslandMode.TimerLive -> Color(0xFFF59E0B)
        is ActiveIslandMode.BatteryAlert -> Color(0xFF22C55E)
        else -> Color(settings.glowColorHex)
    }
}

private fun launchPendingIntentSafe(intent: PendingIntent?) {
    intent ?: return
    runCatching { intent.send() }
}

private fun formatTimestamp(timestampMs: Long): String {
    val diff = System.currentTimeMillis() - timestampMs
    return when {
        diff < 60_000L -> "Just now"
        diff < 3_600_000L -> "${diff / 60_000L}m ago"
        else -> SimpleDateFormat("HH:mm", Locale.US).format(Date(timestampMs))
    }
}

private fun formatSeconds(totalSec: Long): String {
    val m = totalSec / 60
    val s = totalSec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

private fun formatMillis(millis: Long): String {
    val totalSec = millis / 1000L
    val m = totalSec / 60
    val s = totalSec % 60
    val tenths = (millis % 1000L) / 100L
    return String.format(Locale.US, "%02d:%02d.%d", m, s, tenths)
}

private fun formatMillisShort(millis: Long): String {
    val totalSec = (millis / 1000L).coerceAtLeast(0L)
    return formatSeconds(totalSec)
}
