package com.nexusliquid.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nexusliquid.app.model.GlassThemeMode
import com.nexusliquid.app.model.IslandSettings

data class LiquidGlassPalette(
    val backdropTop: Color,
    val backdropMid: Color,
    val backdropBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbTertiary: Color,
    val accent: Color,
    val secondaryAccent: Color,
    val glassSurface: Color,
    val borderTint: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val borderIntensity: Float
)

val LocalLiquidGlassPalette = staticCompositionLocalOf {
    LiquidGlassPalette(
        backdropTop = Color(0xFF04030A),
        backdropMid = Color(0xFF0D0720),
        backdropBottom = Color(0xFF05040B),
        orbPrimary = Color(0xFF8B5CF6),
        orbSecondary = Color(0xFF6366F1),
        orbTertiary = Color(0xFF38BDF8),
        accent = Color(0xFFA855F7),
        secondaryAccent = Color(0xFFC084FC),
        glassSurface = Color(0xFF0A0716),
        borderTint = Color(0xFFC084FC),
        textPrimary = Color(0xFFFAF5FF),
        textSecondary = Color(0xFFD6CCEE),
        borderIntensity = 0.92f
    )
}

fun resolveLiquidGlassPalette(settings: IslandSettings): LiquidGlassPalette {
    val base = when (settings.glassTheme) {
        GlassThemeMode.PURE_LIQUID_GLASS -> LiquidGlassPalette(
            backdropTop = Color(0xFF04060F),
            backdropMid = Color(0xFF0B0F23),
            backdropBottom = Color(0xFF05070E),
            orbPrimary = Color(0xFF7C3AED),
            orbSecondary = Color(0xFF0284C7),
            orbTertiary = Color(0xFF38BDF8),
            accent = Color(0xFF38BDF8),
            secondaryAccent = Color(0xFFA855F7),
            glassSurface = Color(0xFF080E1E),
            borderTint = Color.White,
            textPrimary = Color(0xFFF8FAFC),
            textSecondary = Color(0xFFBAC8DF),
            borderIntensity = settings.borderIntensity
        )
        GlassThemeMode.PURPLE_GLASS -> LiquidGlassPalette(
            backdropTop = Color(0xFF04030A),
            backdropMid = Color(0xFF0D0720),
            backdropBottom = Color(0xFF05040B),
            orbPrimary = Color(0xFF8B5CF6),
            orbSecondary = Color(0xFF6366F1),
            orbTertiary = Color(0xFF38BDF8),
            accent = Color(0xFFA855F7),
            secondaryAccent = Color(0xFFC084FC),
            glassSurface = Color(0xFF0A0716),
            borderTint = Color(0xFFC084FC),
            textPrimary = Color(0xFFFAF5FF),
            textSecondary = Color(0xFFD6CCEE),
            borderIntensity = settings.borderIntensity
        )
        GlassThemeMode.PINK_GLASS -> LiquidGlassPalette(
            backdropTop = Color(0xFF0B030B),
            backdropMid = Color(0xFF1D081B),
            backdropBottom = Color(0xFF090309),
            orbPrimary = Color(0xFFEC4899),
            orbSecondary = Color(0xFFA855F7),
            orbTertiary = Color(0xFFF472B6),
            accent = Color(0xFFEC4899),
            secondaryAccent = Color(0xFFF9A8D4),
            glassSurface = Color(0xFF160816),
            borderTint = Color(0xFFF9A8D4),
            textPrimary = Color(0xFFFDF2F8),
            textSecondary = Color(0xFFEAC2D8),
            borderIntensity = settings.borderIntensity
        )
        GlassThemeMode.BLUE_GLASS -> LiquidGlassPalette(
            backdropTop = Color(0xFF030611),
            backdropMid = Color(0xFF091632),
            backdropBottom = Color(0xFF040712),
            orbPrimary = Color(0xFF3B82F6),
            orbSecondary = Color(0xFF6366F1),
            orbTertiary = Color(0xFF0EA5E9),
            accent = Color(0xFF3B82F6),
            secondaryAccent = Color(0xFF93C5FD),
            glassSurface = Color(0xFF081228),
            borderTint = Color(0xFF93C5FD),
            textPrimary = Color(0xFFEFF6FF),
            textSecondary = Color(0xFFBFDBFE),
            borderIntensity = settings.borderIntensity
        )
        GlassThemeMode.CRYSTAL_GLASS -> LiquidGlassPalette(
            backdropTop = Color(0xFF060B15),
            backdropMid = Color(0xFF101C33),
            backdropBottom = Color(0xFF070C17),
            orbPrimary = Color(0xFF7DD3FC),
            orbSecondary = Color(0xFFA78BFA),
            orbTertiary = Color(0xFFE0F2FE),
            accent = Color(0xFF7DD3FC),
            secondaryAccent = Color(0xFFE0F2FE),
            glassSurface = Color(0xFF0E182B),
            borderTint = Color(0xFFE0F2FE),
            textPrimary = Color(0xFFFFFFFF),
            textSecondary = Color(0xFFD5E4F7),
            borderIntensity = settings.borderIntensity
        )
    }
    return base.copy(
        accent = Color(settings.glowColorHex),
        borderTint = Color(settings.borderColorHex)
    )
}

private val NexusTypography = Typography(
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.4).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )
)

@Composable
fun NexusLiquidTheme(
    settings: IslandSettings,
    content: @Composable () -> Unit
) {
    val palette = resolveLiquidGlassPalette(settings)
    val scheme = darkColorScheme(
        primary = palette.accent,
        onPrimary = Color(0xFF040914),
        secondary = palette.secondaryAccent,
        background = palette.backdropTop,
        surface = palette.glassSurface,
        surfaceVariant = palette.backdropMid,
        onBackground = palette.textPrimary,
        onSurface = palette.textPrimary,
        onSurfaceVariant = palette.textSecondary,
        outline = palette.borderTint
    )

    CompositionLocalProvider(LocalLiquidGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = NexusTypography,
            content = content
        )
    }
}
