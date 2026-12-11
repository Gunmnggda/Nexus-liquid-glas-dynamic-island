package com.nexusliquid.app.ui.components

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.model.IslandSettings
import com.nexusliquid.app.ui.theme.LocalLiquidGlassPalette
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

data class FloatingNavItem(
    val id: String,
    val label: String,
    val icon: ImageVector,
    val activeIcon: ImageVector = icon
)

/**
 * Global layered dark Liquid Glass backdrop with ambient purple/theme glow orbs,
 * subtle light reflections, and hardware-accelerated blur (API 31+) with smooth Galaxy A fallback.
 */
@Composable
fun LiquidGlassBackground(
    settings: IslandSettings,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val transition = rememberInfiniteTransition(label = "liquidBgDrift")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbDrift"
    )

    val blurModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(84.dp)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        palette.backdropTop,
                        palette.backdropMid,
                        palette.backdropBottom
                    )
                )
            )
    ) {
        // Ambient Light Orbs Layer
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(blurModifier)
        ) {
            val w = size.width
            val h = size.height
            val orb1Center = Offset(w * (0.20f + 0.08f * drift), h * (0.14f + 0.04f * drift))
            val orb2Center = Offset(w * (0.84f - 0.07f * drift), h * (0.42f + 0.06f * drift))
            val orb3Center = Offset(w * (0.36f + 0.09f * drift), h * (0.86f - 0.05f * drift))

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbPrimary.copy(alpha = 0.34f),
                        palette.orbPrimary.copy(alpha = 0.12f),
                        Color.Transparent
                    ),
                    center = orb1Center,
                    radius = w * 0.62f
                ),
                center = orb1Center,
                radius = w * 0.62f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbSecondary.copy(alpha = 0.28f),
                        palette.orbSecondary.copy(alpha = 0.09f),
                        Color.Transparent
                    ),
                    center = orb2Center,
                    radius = w * 0.56f
                ),
                center = orb2Center,
                radius = w * 0.56f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.orbTertiary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    center = orb3Center,
                    radius = w * 0.52f
                ),
                center = orb3Center,
                radius = w * 0.52f
            )
        }

        // Subtle refractive specular light streaks
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.045f * settings.glassStrength.coerceIn(0.4f, 1f)),
                        Color.Transparent
                    )
                ),
                start = Offset(-size.width * 0.15f, size.height * 0.18f),
                end = Offset(size.width * 1.1f, size.height * 0.44f),
                strokeWidth = 2.5f
            )
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        palette.accent.copy(alpha = 0.045f),
                        Color.Transparent
                    )
                ),
                start = Offset(size.width * 0.05f, size.height * 0.62f),
                end = Offset(size.width * 1.15f, size.height * 0.85f),
                strokeWidth = 1.8f
            )
        }

        content()
    }
}

/**
 * Translucent Liquid Glass surface card with specular diagonal highlight, luminous thin border,
 * soft ambient shadow, and zero opaque solid fills.
 */
@Composable
fun LiquidGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    accentColor: Color = LocalLiquidGlassPalette.current.accent,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    val shape = RoundedCornerShape(cornerRadius)
    val bStrength = palette.borderIntensity.coerceIn(0.2f, 1.0f)

    val clickMod = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 16.dp,
                shape = shape,
                ambientColor = accentColor.copy(alpha = 0.28f),
                spotColor = Color.Black.copy(alpha = 0.65f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        palette.glassSurface.copy(alpha = 0.72f),
                        palette.glassSurface.copy(alpha = 0.54f)
                    )
                )
            )
            .drawBehind {
                // Specular top-left glass reflection sheen
                drawRoundRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.14f),
                            Color.White.copy(alpha = 0.05f),
                            Color.Transparent
                        ),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.72f, size.height * 0.65f)
                    ),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.36f * bStrength),
                        accentColor.copy(alpha = 0.48f * bStrength),
                        Color.White.copy(alpha = 0.14f * bStrength)
                    )
                ),
                shape = shape
            )
            .then(clickMod)
            .padding(18.dp),
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    LiquidGlassCard(modifier = modifier, content = content)
}

@Composable
fun LiquidGlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    icon: ImageVector? = null,
    accentColor: Color = LocalLiquidGlassPalette.current.accent
) {
    val palette = LocalLiquidGlassPalette.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale = remember { Animatable(1f) }
    val shape = RoundedCornerShape(18.dp)

    LaunchedEffect(pressed) {
        scale.animateTo(
            targetValue = if (pressed) 0.96f else 1f,
            animationSpec = spring(dampingRatio = 0.7f, stiffness = Spring.StiffnessMediumLow)
        )
    }

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
            }
            .shadow(
                elevation = if (primary) 14.dp else 8.dp,
                shape = shape,
                ambientColor = if (primary) accentColor.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.3f),
                spotColor = if (primary) accentColor.copy(alpha = 0.42f) else Color.Black.copy(alpha = 0.3f)
            )
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = if (primary) {
                        listOf(
                            accentColor.copy(alpha = 0.36f),
                            palette.orbPrimary.copy(alpha = 0.24f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.10f),
                            palette.glassSurface.copy(alpha = 0.42f)
                        )
                    }
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = if (primary) {
                        listOf(
                            Color.White.copy(alpha = 0.55f),
                            accentColor.copy(alpha = 0.55f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.White.copy(alpha = 0.10f)
                        )
                    }
                ),
                shape = shape
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (primary) Color.White else palette.textPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
        }
        Text(
            text = text,
            color = if (primary) Color.White else palette.textPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = LocalLiquidGlassPalette.current.accent
) {
    val palette = LocalLiquidGlassPalette.current
    val shape = RoundedCornerShape(16.dp)
    val bgAlpha = if (selected) 0.26f else 0.08f
    val borderColor by animateColorAsState(
        targetValue = if (selected) accentColor.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.18f),
        label = "chipBorder"
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        (if (selected) accentColor else Color.White).copy(alpha = bgAlpha),
                        palette.glassSurface.copy(alpha = if (selected) 0.45f else 0.30f)
                    )
                )
            )
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) Color.White else palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = LocalLiquidGlassPalette.current.accent
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 24.dp else 3.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium),
        label = "switchThumb"
    )
    val trackColor by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.46f) else Color.White.copy(alpha = 0.10f),
        label = "switchTrack"
    )
    val borderColor by animateColorAsState(
        targetValue = if (checked) accentColor.copy(alpha = 0.88f) else Color.White.copy(alpha = 0.28f),
        label = "switchBorder"
    )

    Box(
        modifier = modifier
            .width(52.dp)
            .height(30.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(1.dp, borderColor, CircleShape)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart
    ) {
        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .size(22.dp)
                .shadow(
                    elevation = if (checked) 8.dp else 3.dp,
                    shape = CircleShape,
                    ambientColor = accentColor,
                    spotColor = accentColor
                )
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(Color.White, Color(0xFFE2E8F0))
                    )
                )
        )
    }
}

@Composable
fun GlassSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    accentColor: Color = LocalLiquidGlassPalette.current.accent
) {
    val palette = LocalLiquidGlassPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = palette.textPrimary
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = palette.textSecondary
            )
        }
        LiquidGlassSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            accentColor = accentColor
        )
    }
}

/**
 * Custom Canvas Liquid Glass Slider — no stock Material slider, translucent liquid track + crystal thumb.
 */
@Composable
fun LiquidGlassSlider(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accentColor: Color = LocalLiquidGlassPalette.current.accent
) {
    val palette = LocalLiquidGlassPalette.current
    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val fraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
    var trackWidthPx by remember { mutableFloatStateOf(1f) }

    fun updateFromX(x: Float) {
        val norm = (x / trackWidthPx).coerceIn(0f, 1f)
        onValueChange(valueRange.start + norm * span)
    }

    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = palette.textPrimary
            )
            Text(
                text = valueText,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor
            )
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .onSizeChanged { trackWidthPx = it.width.toFloat().coerceAtLeast(1f) }
                .pointerInput(valueRange) {
                    detectTapGestures { offset -> updateFromX(offset.x) }
                }
                .pointerInput(valueRange) {
                    detectHorizontalDragGestures { change, _ ->
                        change.consume()
                        updateFromX(change.position.x)
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val barHeight = 8.dp.toPx()
                val cy = size.height / 2f
                val top = cy - barHeight / 2f
                val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

                // Frosted inactive trough
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.11f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, barHeight),
                    cornerRadius = radius
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.20f),
                    topLeft = Offset(0f, top),
                    size = Size(size.width, barHeight),
                    cornerRadius = radius,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )

                val thumbX = (size.width * fraction).coerceIn(10.dp.toPx(), size.width - 10.dp.toPx())

                // Liquid filled active track
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.78f),
                            palette.orbPrimary.copy(alpha = 0.90f),
                            Color.White.copy(alpha = 0.85f)
                        ),
                        startX = 0f,
                        endX = thumbX.coerceAtLeast(1f)
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(thumbX.coerceAtLeast(barHeight), barHeight),
                    cornerRadius = radius
                )

                // Soft crystal thumb glow + orb
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            accentColor.copy(alpha = 0.55f),
                            Color.Transparent
                        ),
                        center = Offset(thumbX, cy),
                        radius = 16.dp.toPx()
                    ),
                    center = Offset(thumbX, cy),
                    radius = 16.dp.toPx()
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            accentColor.copy(alpha = 0.92f)
                        ),
                        center = Offset(thumbX - 2.dp.toPx(), cy - 2.dp.toPx()),
                        radius = 10.dp.toPx()
                    ),
                    center = Offset(thumbX, cy),
                    radius = 9.5.dp.toPx()
                )
            }
        }
    }
}

@Composable
fun GlassSliderControl(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit
) {
    LiquidGlassSlider(
        label = label,
        valueText = valueText,
        value = value,
        valueRange = valueRange,
        onValueChange = onValueChange
    )
}

@Composable
fun DashboardMenuRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color = LocalLiquidGlassPalette.current.accent,
    onClick: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    LiquidGlassCard(
        cornerRadius = 20.dp,
        accentColor = accentColor,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(accentColor.copy(alpha = 0.16f))
                    .border(0.75.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = subtitle,
                    fontSize = 12.sp,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = null,
                tint = palette.textSecondary
            )
        }
    }
}

@Composable
fun LiquidGlassTopHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalLiquidGlassPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.09f))
                        .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(14.dp))
                        .clickable(onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Kembali",
                        tint = palette.textPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
            }
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 22.sp),
                    color = palette.textPrimary
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = palette.textSecondary
                    )
                }
            }
        }
        if (trailing != null) {
            trailing()
        }
    }
}

@Composable
fun LiquidGlassNotificationPreviewCard(
    appName: String,
    senderName: String,
    messageBody: String,
    accentColor: Color,
    isContentHidden: Boolean = false
) {
    val palette = LocalLiquidGlassPalette.current
    LiquidGlassCard(cornerRadius = 22.dp, accentColor = accentColor) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.24f))
                    .border(1.dp, accentColor.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = appName,
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isContentHidden) appName else senderName,
                    color = palette.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = "$appName · Baru saja",
                    color = accentColor,
                    fontSize = 11.sp
                )
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(0.75.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text("Pratinjau", fontSize = 10.sp, color = palette.textSecondary)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = if (isContentHidden) "Pratinjau pesan disembunyikan oleh Mode Privasi" else messageBody,
            color = palette.textSecondary,
            fontSize = 12.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun LiquidGlassDialog(
    visible: Boolean,
    title: String,
    message: String,
    confirmLabel: String,
    dismissLabel: String = "Batal",
    accentColor: Color = LocalLiquidGlassPalette.current.accent,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = LocalLiquidGlassPalette.current
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.93f, animationSpec = spring(dampingRatio = 0.8f)),
        exit = fadeOut(tween(140)) + scaleOut(targetScale = 0.93f)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.56f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            LiquidGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    ),
                cornerRadius = 26.dp,
                accentColor = accentColor
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = message,
                    fontSize = 13.sp,
                    color = palette.textSecondary,
                    lineHeight = 19.sp
                )
                Spacer(Modifier.height(18.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LiquidGlassButton(
                        text = dismissLabel,
                        onClick = onDismiss,
                        primary = false,
                        modifier = Modifier.weight(1f)
                    )
                    LiquidGlassButton(
                        text = confirmLabel,
                        onClick = onConfirm,
                        primary = true,
                        accentColor = accentColor,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

/**
 * Floating translucent glass bottom navigation capsule.
 * Icons morph when selected, label expands smoothly, zero solid background fill.
 */
@Composable
fun FloatingLiquidNavBar(
    items: List<FloatingNavItem>,
    selectedId: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLiquidGlassPalette.current
    val pillShape = RoundedCornerShape(34.dp)
    val accent = palette.accent

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .shadow(
                    elevation = 24.dp,
                    shape = pillShape,
                    ambientColor = accent.copy(alpha = 0.36f),
                    spotColor = palette.orbPrimary.copy(alpha = 0.36f)
                )
                .clip(pillShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.13f),
                            palette.glassSurface.copy(alpha = 0.56f),
                            palette.glassSurface.copy(alpha = 0.42f)
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            Color.White.copy(alpha = 0.46f),
                            accent.copy(alpha = 0.36f),
                            Color.White.copy(alpha = 0.16f)
                        )
                    ),
                    shape = pillShape
                )
                .padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val selected = item.id == selectedId
                val bgColor by animateColorAsState(
                    targetValue = if (selected) accent.copy(alpha = 0.24f) else Color.Transparent,
                    label = "navBg"
                )
                val fgColor by animateColorAsState(
                    targetValue = if (selected) Color.White else palette.textSecondary,
                    label = "navFg"
                )
                val pillBorder by animateColorAsState(
                    targetValue = if (selected) accent.copy(alpha = 0.55f) else Color.Transparent,
                    label = "navBorder"
                )

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(bgColor)
                        .border(0.75.dp, pillBorder, RoundedCornerShape(24.dp))
                        .clickable { onSelect(item.id) }
                        .padding(horizontal = if (selected) 14.dp else 11.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) item.activeIcon else item.icon,
                        contentDescription = item.label,
                        tint = if (selected) accent else fgColor,
                        modifier = Modifier.size(20.dp)
                    )
                    AnimatedVisibility(
                        visible = selected,
                        enter = fadeIn() + expandHorizontally(spring(stiffness = Spring.StiffnessMedium)),
                        exit = fadeOut() + shrinkHorizontally(spring(stiffness = Spring.StiffnessMedium))
                    ) {
                        Row {
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = item.label,
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
