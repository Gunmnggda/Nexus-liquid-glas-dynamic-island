package com.nexusliquid.app.overlay

import android.app.PendingIntent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.ClearAll
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FiberManualRecord
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.live.ActivityFeedbackManager
import com.nexusliquid.app.live.LiveActivityManager
import com.nexusliquid.app.model.ActiveIslandMode
import com.nexusliquid.app.model.DesignPreset
import com.nexusliquid.app.model.ExpandAnimationStyle
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.model.NotificationItem
import com.nexusliquid.app.tools.QuickToolsManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LiquidGlassOverlayHost(
    settings: IslandSettings,
    activeMode: ActiveIslandMode,
    activeStack: List<ActiveIslandMode>,
    stackedBackModes: List<ActiveIslandMode>,
    notificationHistory: List<NotificationItem>,
    isExpanded: Boolean,
    isNotificationCenterOpen: Boolean,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onSwapStack: () -> Unit,
    onSelectStackActivity: (String) -> Unit,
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
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        LiquidGlassIslandOverlay(
            settings = settings,
            activeMode = activeMode,
            activeStack = activeStack,
            stackedBackModes = stackedBackModes,
            notificationCount = notificationHistory.size,
            isExpanded = isExpanded,
            onToggleExpand = onToggleExpand,
            onCollapse = onCollapse,
            onHidePopupOnly = onHidePopupOnly,
            onSwapStack = onSwapStack,
            onSelectStackActivity = onSelectStackActivity,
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
                scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = settings.springDamping.coerceIn(0.45f, 0.95f))
                ),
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
    activeStack: List<ActiveIslandMode> = listOfNotNull(activeMode.takeUnless { it is ActiveIslandMode.Idle }),
    stackedBackModes: List<ActiveIslandMode> = emptyList(),
    notificationCount: Int,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onSwapStack: () -> Unit = {},
    onSelectStackActivity: (String) -> Unit = {},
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
    val backActivity = stackedBackModes.firstOrNull()
    val backAccentColor = backActivity?.let { resolveModeAccentColor(it, settings) } ?: accentColor

    val baseSpeed = if (isExpanded) settings.animationSpeedMultiplier else settings.collapseSpeedMultiplier
    val speedScale = (baseSpeed * settings.animationIntensity).coerceIn(0.5f, 2.2f)
    val springStiffness = Spring.StiffnessMediumLow * speedScale
    val dampingRatio = settings.springDamping.coerceIn(0.48f, 0.94f)

    val cutoutTopOffset = if (isExpanded && settings.avoidCenterCameraCutout) 18f else 0f

    val targetWidth = when {
        isExpanded -> settings.expandedWidthDp.coerceIn(296f, 384f).dp
        activeMode is ActiveIslandMode.IncomingCall -> (settings.capsuleWidthDp + 58f).coerceAtMost(320f).dp
        activeMode is ActiveIslandMode.NotificationAlert -> (settings.capsuleWidthDp + 56f).coerceAtMost(318f).dp
        activeMode is ActiveIslandMode.DownloadProgress -> (settings.capsuleWidthDp + 48f).coerceAtMost(310f).dp
        activeMode !is ActiveIslandMode.Idle -> (settings.capsuleWidthDp + 28f).coerceAtMost(298f).dp
        else -> settings.capsuleWidthDp.dp
    }

    val stackBarExtraHeight = if (isExpanded && activeStack.size > 1) 38f else 0f
    val targetHeight = when {
        isExpanded -> when (activeMode) {
            is ActiveIslandMode.MediaPlayback -> (settings.expandedHeightDp + 34f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(188f).dp
            is ActiveIslandMode.NotificationAlert -> (settings.expandedHeightDp + 22f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(168f).dp
            is ActiveIslandMode.QuickPanel -> (settings.expandedHeightDp + 18f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(166f).dp
            is ActiveIslandMode.IncomingCall -> (settings.expandedHeightDp + 6f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(148f).dp
            is ActiveIslandMode.DownloadProgress -> (settings.expandedHeightDp - 4f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(138f).dp
            else -> (settings.expandedHeightDp - 8f + cutoutTopOffset + stackBarExtraHeight).coerceAtLeast(134f).dp
        }
        else -> settings.capsuleHeightDp.dp
    }

    val sizeAnimSpecDp: FiniteAnimationSpec<Dp> = when (settings.expandStyle) {
        ExpandAnimationStyle.SPRING -> spring<Dp>(dampingRatio = dampingRatio, stiffness = springStiffness)
        ExpandAnimationStyle.SMOOTH_EASE -> tween<Dp>((240 / speedScale).toInt().coerceAtLeast(100), easing = FastOutSlowInEasing)
        ExpandAnimationStyle.SNAPPY -> spring<Dp>(dampingRatio = 0.86f, stiffness = Spring.StiffnessMedium * speedScale)
    }

    val animatedWidth by animateDpAsState(targetValue = targetWidth, animationSpec = sizeAnimSpecDp, label = "islandWidth")
    val animatedHeight by animateDpAsState(targetValue = targetHeight, animationSpec = sizeAnimSpecDp, label = "islandHeight")
    val animatedRadius by animateDpAsState(
        targetValue = if (isExpanded) (settings.cornerRadiusDp + 6f).dp else settings.cornerRadiusDp.dp,
        animationSpec = sizeAnimSpecDp,
        label = "islandRadius"
    )

    var verticalDrag by remember { mutableFloatStateOf(0f) }
    var horizontalDrag by remember { mutableFloatStateOf(0f) }

    val effectiveAlpha = (settings.backgroundAlpha * settings.transparency).coerceIn(0.76f, 0.96f)
    val baseSurfaceColor = when (settings.designPreset) {
        DesignPreset.IOS_INSPIRED -> Color(0xFF05060A)
        DesignPreset.ULTRA_MINIMAL -> Color(0xFF070910)
        else -> Color(settings.backgroundColorHex)
    }.copy(alpha = effectiveAlpha)

    val contentColor = Color(0xFFFAF5FF)
    val glassShape = RoundedCornerShape(animatedRadius)
    val borderColor = Color(settings.borderColorHex)
    val borderAlpha = (settings.borderAlpha * settings.borderIntensity.coerceIn(0.45f, 1.25f)).coerceIn(0.32f, 0.98f)
    val borderBrush = Brush.linearGradient(
        colors = listOf(
            Color.White.copy(alpha = (borderAlpha * 0.72f).coerceAtMost(0.95f)),
            accentColor.copy(alpha = (borderAlpha + 0.18f).coerceAtMost(0.98f)),
            borderColor.copy(alpha = (borderAlpha + 0.10f).coerceAtMost(0.95f)),
            Color(0xFF38BDF8).copy(alpha = (borderAlpha * 0.65f).coerceAtMost(0.90f))
        )
    )

    val glowAlpha = (settings.glowIntensity * 0.72f).coerceIn(0.18f, 0.84f)

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Kotak luar untuk efek lapisan tumpukan di belakang (tampak mengintip di bawah kapsul utama saat bertumpuk)
        Box(contentAlignment = Alignment.TopCenter) {
            if (!isExpanded && backActivity != null) {
                Box(
                    modifier = Modifier
                        .offset(y = 5.dp)
                        .width((animatedWidth - 16.dp).coerceAtLeast(100.dp))
                        .height(animatedHeight)
                        .clip(glassShape)
                        .background(Color(0xFF070512).copy(alpha = 0.84f))
                        .border(
                            width = 0.95.dp,
                            color = backAccentColor.copy(alpha = 0.72f),
                            shape = glassShape
                        )
                        .clickable { onSwapStack() }
                )
            }

            // Kapsul Utama Dynamic Island (Obsidian Neon-Violet Liquid Glass tanpa blur kabur)
            Box(
                modifier = Modifier
                    .width(animatedWidth)
                    .height(animatedHeight)
                    .shadow(
                        elevation = if (isExpanded) (18f + 10f * settings.glowIntensity).dp else (10f + 7f * settings.glowIntensity).dp,
                        shape = glassShape,
                        ambientColor = accentColor.copy(alpha = glowAlpha),
                        spotColor = accentColor.copy(alpha = glowAlpha)
                    )
                    .clip(glassShape)
                    .border(width = 1.15.dp, brush = borderBrush, shape = glassShape)
                    .pointerInput(isExpanded, activeMode) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (verticalDrag < -34f) {
                                    if (activeMode is ActiveIslandMode.NotificationAlert) {
                                        onHidePopupOnly()
                                    } else {
                                        onCollapse()
                                    }
                                } else if (verticalDrag > 38f) {
                                    onOpenNotificationCenter()
                                }
                                verticalDrag = 0f
                            },
                            onVerticalDrag = { _, dragAmount ->
                                verticalDrag += dragAmount
                            }
                        )
                    }
                    .pointerInput(backActivity) {
                        detectHorizontalDragGestures(
                            onDragEnd = {
                                if (kotlin.math.abs(horizontalDrag) > 36f && backActivity != null) {
                                    onSwapStack()
                                }
                                horizontalDrag = 0f
                            },
                            onHorizontalDrag = { _, dragAmount ->
                                horizontalDrag += dragAmount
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
                                is ActiveIslandMode.IncomingCall -> {
                                    launchPendingIntentSafe(activeMode.call.contentIntent)
                                    onCollapse()
                                }
                                is ActiveIslandMode.MediaPlayback -> onLaunchMediaApp()
                                else -> onOpenNotificationCenter()
                            }
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Lapisan Obsidian Liquid Glass tajam dengan specular edge & pendar neon halus
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    baseSurfaceColor,
                                    Color(0xFF0C071E).copy(alpha = (effectiveAlpha + 0.04f).coerceAtMost(0.97f)),
                                    Color(0xFF060410).copy(alpha = effectiveAlpha)
                                )
                            )
                        )
                        .drawBehind {
                            val r = animatedRadius.toPx()
                            drawRoundRect(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.22f * settings.glassStrength.coerceIn(0.35f, 1f)),
                                        Color.White.copy(alpha = 0.09f * settings.glassStrength.coerceIn(0.3f, 1f)),
                                        Color.Transparent
                                    ),
                                    start = Offset.Zero,
                                    end = Offset(size.width * 0.78f, size.height * 0.55f)
                                ),
                                cornerRadius = CornerRadius(r, r)
                            )
                        }
                )

                // Konten Kapsul
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (isExpanded) 16.dp else 12.dp,
                            end = if (isExpanded) 16.dp else 12.dp,
                            top = if (isExpanded) (12f + cutoutTopOffset).dp else 5.dp,
                            bottom = if (isExpanded) 12.dp else 5.dp
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    AnimatedContent(
                        targetState = Pair(isExpanded, activeMode.stackKey),
                        transitionSpec = {
                            val enterAnim = fadeIn(tween((settings.fadeDurationMs / speedScale).toInt().coerceAtLeast(90))) +
                                scaleIn(initialScale = 0.96f, animationSpec = tween(180))
                            val exitAnim = fadeOut(tween(((settings.fadeDurationMs * 0.7f) / speedScale).toInt().coerceAtLeast(70)))
                            (enterAnim togetherWith exitAnim).using(SizeTransform(clip = false))
                        },
                        label = "islandContentMorph"
                    ) { (expanded, _) ->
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
                                settings = settings,
                                activeMode = activeMode,
                                activeStack = activeStack,
                                notificationCount = notificationCount,
                                accentColor = accentColor,
                                contentColor = contentColor,
                                onCollapse = onCollapse,
                                onHidePopupOnly = onHidePopupOnly,
                                onSelectStackActivity = onSelectStackActivity,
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

        // Kapsul Mini Tambahan (Tumpukan Belakang) di samping kapsul utama: ketuk untuk tukar instan!
        AnimatedVisibility(
            visible = !isExpanded && backActivity != null,
            enter = fadeIn(tween(200)) + scaleIn(initialScale = 0.75f, animationSpec = spring(dampingRatio = 0.7f)) + slideInHorizontally { -16 },
            exit = fadeOut(tween(150)) + scaleOut(targetScale = 0.75f) + slideOutHorizontally { -16 }
        ) {
            if (backActivity != null) {
                StackedBackBadgePill(
                    backMode = backActivity,
                    stackedCount = stackedBackModes.size,
                    accentColor = backAccentColor,
                    surfaceColor = baseSurfaceColor,
                    heightDp = settings.capsuleHeightDp.dp,
                    onClick = onSwapStack
                )
            }
        }
    }
}

@Composable
private fun StackedBackBadgePill(
    backMode: ActiveIslandMode,
    stackedCount: Int,
    accentColor: Color,
    surfaceColor: Color,
    heightDp: Dp,
    onClick: () -> Unit
) {
    val pillShape = CircleShape
    Box(
        modifier = Modifier
            .height(heightDp)
            .shadow(
                elevation = 10.dp,
                shape = pillShape,
                ambientColor = accentColor.copy(alpha = 0.45f),
                spotColor = accentColor.copy(alpha = 0.45f)
            )
            .clip(pillShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        surfaceColor,
                        accentColor.copy(alpha = 0.24f)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    listOf(
                        Color.White.copy(alpha = 0.55f),
                        accentColor.copy(alpha = 0.68f)
                    )
                ),
                shape = pillShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            ActivityModeMiniIcon(mode = backMode, accentColor = accentColor, sizeDp = 16.dp)
            if (stackedCount > 1) {
                Text(
                    text = "+$stackedCount",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            } else {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Tukar ke depan",
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(13.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityModeMiniIcon(
    mode: ActiveIslandMode,
    accentColor: Color,
    sizeDp: Dp = 18.dp
) {
    when (mode) {
        is ActiveIslandMode.IncomingCall -> {
            Icon(Icons.Rounded.Call, null, tint = Color(0xFF22C55E), modifier = Modifier.size(sizeDp))
        }
        is ActiveIslandMode.NotificationAlert -> {
            val bmp = mode.item.senderAvatarBitmap ?: mode.item.appIconBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = mode.item.appName,
                    modifier = Modifier
                        .size(sizeDp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Rounded.Notifications, null, tint = accentColor, modifier = Modifier.size(sizeDp))
            }
        }
        is ActiveIslandMode.DownloadProgress -> {
            Icon(Icons.Rounded.Download, null, tint = Color(0xFFC084FC), modifier = Modifier.size(sizeDp))
        }
        is ActiveIslandMode.MediaPlayback -> {
            val art = mode.media.albumArt
            if (art != null) {
                Image(
                    bitmap = art.asImageBitmap(),
                    contentDescription = mode.media.title,
                    modifier = Modifier
                        .size(sizeDp)
                        .clip(RoundedCornerShape(5.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(Icons.Rounded.MusicNote, null, tint = accentColor, modifier = Modifier.size(sizeDp))
            }
        }
        is ActiveIslandMode.ScreenRecording -> {
            Icon(Icons.Rounded.FiberManualRecord, null, tint = Color(0xFFEF4444), modifier = Modifier.size(sizeDp - 2.dp))
        }
        is ActiveIslandMode.TimerLive, is ActiveIslandMode.StopwatchLive -> {
            Icon(Icons.Rounded.Timer, null, tint = accentColor, modifier = Modifier.size(sizeDp))
        }
        is ActiveIslandMode.BatteryAlert -> {
            Icon(Icons.Rounded.BatteryChargingFull, null, tint = Color(0xFF22C55E), modifier = Modifier.size(sizeDp))
        }
        is ActiveIslandMode.AudioIndicator -> {
            Icon(Icons.Rounded.GraphicEq, null, tint = accentColor, modifier = Modifier.size(sizeDp))
        }
        ActiveIslandMode.QuickPanel -> {
            Icon(Icons.Rounded.Tune, null, tint = Color(0xFFC084FC), modifier = Modifier.size(sizeDp))
        }
        ActiveIslandMode.Idle -> {
            Icon(Icons.Rounded.WorkspacePremium, null, tint = accentColor, modifier = Modifier.size(sizeDp))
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
    val cutoutGap = if (settings.avoidCenterCameraCutout) settings.cameraCutoutWidthDp.coerceIn(0f, 52f).dp else 8.dp

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        when (activeMode) {
            is ActiveIslandMode.IncomingCall -> {
                val call = activeMode.call
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E).copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Call, "Panggilan", tint = Color(0xFF22C55E), modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = call.callerName,
                        color = contentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Row(
                    modifier = Modifier.weight(0.75f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = "Masuk",
                        color = Color(0xFF4ADE80),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.width(5.dp))
                    EqualizerBars(isPlaying = true, color = Color(0xFF22C55E))
                }
            }

            is ActiveIslandMode.NotificationAlert -> {
                val item = activeMode.item
                val avatar = if (settings.hideNotificationContent) item.appIconBitmap else (item.senderAvatarBitmap ?: item.appIconBitmap)
                Box(
                    modifier = Modifier.weight(0.85f),
                    contentAlignment = Alignment.CenterStart
                ) {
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
                }
                Spacer(Modifier.width(cutoutGap))
                Row(
                    modifier = Modifier.weight(1.45f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!settings.iconOnlyMode) {
                        Text(
                            text = if (settings.hideNotificationContent) item.appName else item.senderName,
                            color = contentColor,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                    Spacer(Modifier.width(5.dp))
                    EqualizerBars(isPlaying = true, color = accentColor)
                }
            }

            is ActiveIslandMode.DownloadProgress -> {
                val dl = activeMode.download
                Row(
                    modifier = Modifier.weight(1.1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF7C3AED).copy(alpha = 0.28f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Download, "Mengunduh", tint = Color(0xFFC084FC), modifier = Modifier.size(13.dp))
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = dl.title,
                        color = contentColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = "${dl.progressPercent}%",
                    color = Color(0xFFC084FC),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            is ActiveIslandMode.MediaPlayback -> {
                val media = activeMode.media
                Row(
                    modifier = Modifier.weight(0.85f),
                    verticalAlignment = Alignment.CenterVertically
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
                }
                Spacer(Modifier.width(cutoutGap))
                Row(
                    modifier = Modifier.weight(1.55f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = media.title,
                        color = contentColor,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    EqualizerBars(isPlaying = media.isPlaying, color = accentColor)
                }
            }

            is ActiveIslandMode.ScreenRecording -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FiberManualRecord,
                        contentDescription = "Merekam",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "REKAM",
                        color = contentColor,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = formatSeconds(activeMode.recording.elapsedSeconds),
                    color = Color(0xFFFCA5A5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            is ActiveIslandMode.TimerLive -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        tint = Color(0xFFF59E0B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (activeMode.timer.isFinished) "Selesai" else activeMode.timer.label,
                        color = contentColor,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = formatSeconds(activeMode.timer.remainingSeconds),
                    color = Color(0xFFFBBF24),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.StopwatchLive -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Stopwatch",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = "Waktu",
                        color = contentColor,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = formatMillis(activeMode.stopwatch.elapsedMillis),
                    color = accentColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.BatteryAlert -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BatteryChargingFull,
                        contentDescription = "Baterai",
                        tint = Color(0xFF22C55E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (activeMode.battery.isCharging) "Mengisi" else "Baterai",
                        color = contentColor,
                        fontSize = 11.sp
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = "${activeMode.battery.levelPercent}%",
                    color = Color(0xFF4ADE80),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            is ActiveIslandMode.AudioIndicator -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GraphicEq,
                        contentDescription = "Audio",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = activeMode.audio.modeLabel,
                        color = contentColor,
                        fontSize = 10.5.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                EqualizerBars(isPlaying = true, color = accentColor)
            }

            ActiveIslandMode.QuickPanel -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Rounded.Wifi, null, tint = Color(0xFF38BDF8), modifier = Modifier.size(14.dp))
                    Icon(Icons.Rounded.Bluetooth, null, tint = Color(0xFFC084FC), modifier = Modifier.size(14.dp))
                    Icon(Icons.Rounded.FlashlightOn, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(14.dp))
                }
                Spacer(Modifier.width(cutoutGap))
                Text(
                    text = "Panel Cepat",
                    color = Color(0xFFC084FC),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            ActiveIslandMode.Idle -> {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(21.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.24f))
                            .border(0.9.dp, accentColor.copy(alpha = 0.72f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = "NEXUS",
                            tint = Color(0xFFE9D5FF),
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF22C55E))
                    )
                }
                Spacer(Modifier.width(cutoutGap))
                Row(
                    modifier = Modifier.weight(1.1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End
                ) {
                    if (notificationCount > 0) {
                        Icon(
                            imageVector = Icons.Rounded.Notifications,
                            contentDescription = "Notifikasi",
                            tint = accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "$notificationCount",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(6.dp))
                    } else {
                        Text(
                            text = "NEXUS",
                            color = contentColor.copy(alpha = 0.90f),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Spacer(Modifier.width(6.dp))
                    }
                    EqualizerBars(isPlaying = true, color = accentColor)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExpandedLiquidPanel(
    settings: IslandSettings,
    activeMode: ActiveIslandMode,
    activeStack: List<ActiveIslandMode>,
    notificationCount: Int,
    accentColor: Color,
    contentColor: Color,
    onCollapse: () -> Unit,
    onHidePopupOnly: () -> Unit,
    onSelectStackActivity: (String) -> Unit,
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
    val context = LocalContext.current
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (activeMode) {
            is ActiveIslandMode.IncomingCall -> {
                val call = activeMode.call
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E).copy(alpha = 0.22f))
                                .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.65f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, "Panggilan Masuk", tint = Color(0xFF4ADE80), modifier = Modifier.size(22.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Panggilan Masuk · ${call.appName}",
                                color = Color(0xFF4ADE80),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = call.callerName,
                                color = contentColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEF4444))
                                .clickable {
                                    launchPendingIntentSafe(call.declineIntent)
                                    LiveActivityManager.clearIncomingCallByKey(call.key)
                                    onCollapse()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CallEnd, "Tolak", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF22C55E))
                                .clickable {
                                    launchPendingIntentSafe(call.answerIntent ?: call.contentIntent)
                                    onCollapse()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Call, "Terima", tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                    }
                }
            }

            is ActiveIslandMode.DownloadProgress -> {
                val dl = activeMode.download
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF7C3AED).copy(alpha = 0.28f))
                                    .border(1.dp, Color(0xFFC084FC).copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.Download, null, tint = Color(0xFFE9D5FF), modifier = Modifier.size(20.dp))
                            }
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = dl.title,
                                    color = contentColor,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (dl.detailText.isNotBlank()) {
                                    Text(
                                        text = dl.detailText,
                                        color = contentColor.copy(alpha = 0.72f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${dl.progressPercent}%",
                            color = Color(0xFFC084FC),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .clickable {
                                    launchPendingIntentSafe(dl.cancelIntent)
                                    LiveActivityManager.clearDownloadProgressByKey(dl.key)
                                    onCollapse()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, "Batalkan Unduhan", tint = contentColor, modifier = Modifier.size(15.dp))
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth((dl.progressPercent / 100f).coerceIn(0.03f, 1f))
                                .height(7.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF7C3AED), Color(0xFFC084FC), Color(0xFF38BDF8))
                                    )
                                )
                        )
                    }
                }
            }

            is ActiveIslandMode.NotificationAlert -> {
                val item = activeMode.item
                val isHidden = settings.hideNotificationContent || item.isSensitive
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val avatar = if (isHidden) item.appIconBitmap else (item.senderAvatarBitmap ?: item.appIconBitmap)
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
                                text = if (isHidden) item.appName else item.senderName,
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
                                contentDescription = "Buka Pusat Notifikasi",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(onClick = onHidePopupOnly, modifier = Modifier.size(30.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Tutup Pop-up",
                                tint = contentColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = if (isHidden) "Isi pesan disembunyikan oleh Mode Privasi" else item.messageBody,
                        color = contentColor.copy(alpha = 0.90f),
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
                            text = "Buka ${item.appName}",
                            color = accentColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.16f))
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
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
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
                                color = contentColor.copy(alpha = 0.72f),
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

                    Spacer(Modifier.height(8.dp))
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
                        IconButton(onClick = onPrevTrack, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipPrevious, "Sebelumnya", tint = contentColor)
                        }
                        IconButton(onClick = onPlayPause, modifier = Modifier.size(40.dp)) {
                            Icon(
                                imageVector = if (media.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Putar atau Jeda",
                                tint = contentColor,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(onClick = onNextTrack, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.SkipNext, "Berikutnya", tint = contentColor)
                        }
                        IconButton(onClick = onOpenNotificationCenter, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Rounded.Notifications, "Pusat Notifikasi", tint = accentColor)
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
                            Text("Merekam Layar", color = contentColor, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(formatSeconds(activeMode.recording.elapsedSeconds), color = Color(0xFFFCA5A5), fontSize = 12.sp)
                        }
                    }
                    if (activeMode.recording.canStopProgrammatically && activeMode.recording.stopIntent != null) {
                        IconButton(onClick = {
                            launchPendingIntentSafe(activeMode.recording.stopIntent)
                            onCollapse()
                        }) {
                            Icon(Icons.Rounded.Stop, "Hentikan Rekaman", tint = Color(0xFFEF4444))
                        }
                    } else {
                        Text(
                            text = "Hentikan dari Panel Cepat",
                            color = contentColor.copy(alpha = 0.68f),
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
                            text = if (activeMode.timer.isFinished) "Timer Selesai" else activeMode.timer.label,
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
                                    contentDescription = "Jeda/Lanjut",
                                    tint = contentColor
                                )
                            }
                        }
                        IconButton(onClick = onStopTimer) {
                            Icon(Icons.Rounded.Stop, "Hentikan Timer", tint = Color(0xFFEF4444))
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
                                contentDescription = "Jeda/Lanjut",
                                tint = contentColor
                            )
                        }
                        IconButton(onClick = onResetStopwatch) {
                            Icon(Icons.Rounded.Stop, "Reset", tint = Color(0xFFEF4444))
                        }
                    }
                }
            }

            is ActiveIslandMode.QuickPanel -> {
                val torchOn by QuickToolsManager.torchEnabled.collectAsState()
                val wifiOn by QuickToolsManager.wifiEnabled.collectAsState()
                val btOn by QuickToolsManager.bluetoothEnabled.collectAsState()
                val brightness by QuickToolsManager.brightnessPercent.collectAsState()
                var trackW by remember { mutableFloatStateOf(1f) }

                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Panel Cepat NEXUS", color = contentColor, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable {
                                    LiveActivityManager.closeQuickPanelMode()
                                    onCollapse()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Close, "Tutup Panel Cepat", tint = contentColor, modifier = Modifier.size(15.dp))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IslandQuickToggleCircle(
                            icon = Icons.Rounded.Wifi,
                            label = "Wi-Fi",
                            active = wifiOn,
                            accent = Color(0xFF38BDF8),
                            onClick = { QuickToolsManager.openWifiPanel(context) }
                        )
                        IslandQuickToggleCircle(
                            icon = Icons.Rounded.Bluetooth,
                            label = "Bluetooth",
                            active = btOn,
                            accent = Color(0xFFA855F7),
                            onClick = { QuickToolsManager.openBluetoothSettings(context) }
                        )
                        IslandQuickToggleCircle(
                            icon = Icons.Rounded.FlashlightOn,
                            label = "Senter",
                            active = torchOn,
                            accent = Color(0xFFFBBF24),
                            onClick = { QuickToolsManager.toggleFlashlight(context) }
                        )
                        IslandQuickToggleCircle(
                            icon = Icons.Rounded.AirplanemodeActive,
                            label = "Pesawat",
                            active = false,
                            accent = Color(0xFFC084FC),
                            onClick = { QuickToolsManager.openAirplaneSettings(context) }
                        )
                    }

                    // Baris Kecerahan Layar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.WbSunny, null, tint = Color(0xFFE9D5FF), modifier = Modifier.size(16.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(18.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.12f))
                                .border(0.75.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                                .onSizeChanged { trackW = it.width.toFloat().coerceAtLeast(1f) }
                                .pointerInput(Unit) {
                                    detectTapGestures { offset ->
                                        val pct = ((offset.x / trackW) * 100f).toInt().coerceIn(5, 100)
                                        QuickToolsManager.setBrightnessPercent(context, pct)
                                    }
                                }
                                .pointerInput(Unit) {
                                    detectHorizontalDragGestures { change, _ ->
                                        change.consume()
                                        val pct = ((change.position.x / trackW) * 100f).toInt().coerceIn(5, 100)
                                        QuickToolsManager.setBrightnessPercent(context, pct)
                                    }
                                },
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((brightness / 100f).coerceIn(0.08f, 1f))
                                    .height(18.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF7C3AED), Color(0xFFC084FC), Color.White.copy(alpha = 0.90f))
                                        )
                                    )
                            )
                        }
                        Text(
                            text = "${brightness}%",
                            color = Color(0xFFE9D5FF),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            else -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.24f))
                                .border(1.dp, accentColor.copy(alpha = 0.72f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, "NEXUS", tint = Color(0xFFE9D5FF), modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(10.dp))
                        Column {
                            Text("NEXUS Dynamic Island", color = contentColor, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF22C55E)))
                                Text(
                                    text = "Online • 24/7",
                                    color = Color(0xFF4ADE80),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Panel Cepat",
                            color = Color.White,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.26f))
                                .border(0.75.dp, accentColor.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .clickable { LiveActivityManager.openQuickPanelMode() }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                        Text(
                            text = "Pusat ($notificationCount)",
                            color = accentColor,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { onOpenNotificationCenter() }
                                .padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Pengalih Tumpukan Aktivitas (muncul bila ada > 1 aktivitas berjalan bersamaan!)
        if (activeStack.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = "Tukar",
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                activeStack.forEach { stackItem ->
                    val isFront = stackItem.stackKey == activeMode.stackKey
                    val itemColor = resolveModeAccentColor(stackItem, settings)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isFront) itemColor.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.07f))
                            .border(
                                width = 0.75.dp,
                                color = if (isFront) itemColor.copy(alpha = 0.8f) else Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onSelectStackActivity(stackItem.stackKey) }
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ActivityModeMiniIcon(mode = stackItem, accentColor = itemColor, sizeDp = 12.dp)
                        Text(
                            text = stackItem.shortLabel,
                            color = if (isFront) Color.White else contentColor.copy(alpha = 0.75f),
                            fontSize = 10.sp,
                            fontWeight = if (isFront) FontWeight.SemiBold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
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
                        text = "Pusat Notifikasi Liquid Glass",
                        color = contentColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "${notifications.size} notifikasi aktif tersimpan",
                        color = mutedColor,
                        fontSize = 11.sp
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (hasClearable) {
                        IconButton(onClick = onClearAllDismissible, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.ClearAll,
                                contentDescription = "Bersihkan semua notifikasi",
                                tint = accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Tutup Pusat Notifikasi",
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
                        text = "Belum ada notifikasi aktif",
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
                                // Header Grup Aplikasi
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

                                // Kartu Notifikasi Individual
                                appItems.forEach { item ->
                                    val isHidden = settings.hideNotificationContent || item.isSensitive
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
                                                text = if (isHidden) item.appName else item.senderName,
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
                                            text = if (isHidden) "Isi pesan disembunyikan" else item.messageBody,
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
                                                    contentDescription = "Buka",
                                                    tint = appAccent,
                                                    modifier = Modifier.size(11.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text("Buka", color = appAccent, fontSize = 10.sp, fontWeight = FontWeight.SemiBold)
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
                                                        contentDescription = "Hapus",
                                                        tint = Color(0xFFF87171),
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                    Spacer(Modifier.width(3.dp))
                                                    Text("Hapus", color = Color(0xFFF87171), fontSize = 10.sp)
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

@Composable
private fun IslandQuickToggleCircle(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    active: Boolean,
    accent: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    if (active) Brush.linearGradient(listOf(accent.copy(alpha = 0.85f), Color(0xFF7C3AED)))
                    else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.14f), Color.White.copy(alpha = 0.06f)))
                )
                .border(
                    width = 1.dp,
                    color = if (active) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.22f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
        }
        Text(
            text = label,
            color = if (active) Color.White else Color.White.copy(alpha = 0.74f),
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

private fun resolveModeAccentColor(mode: ActiveIslandMode, settings: IslandSettings): Color {
    if (!settings.adaptiveGlowFromApp) return Color(settings.glowColorHex)
    return when (mode) {
        is ActiveIslandMode.IncomingCall -> Color(0xFF22C55E)
        is ActiveIslandMode.NotificationAlert -> Color(mode.item.accentColorHex)
        is ActiveIslandMode.DownloadProgress -> Color(0xFFC084FC)
        is ActiveIslandMode.MediaPlayback -> Color(mode.media.accentColorHex)
        is ActiveIslandMode.ScreenRecording -> Color(0xFFEF4444)
        is ActiveIslandMode.TimerLive -> Color(0xFFF59E0B)
        is ActiveIslandMode.BatteryAlert -> Color(0xFF22C55E)
        ActiveIslandMode.QuickPanel -> Color(0xFFA855F7)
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
        diff < 60_000L -> "Baru saja"
        diff < 3_600_000L -> "${diff / 60_000L}m lalu"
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
