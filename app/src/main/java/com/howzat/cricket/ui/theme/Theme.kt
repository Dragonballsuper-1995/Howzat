package com.howzat.cricket.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

@Immutable
data class HowzatExtraColors(
    val isDark: Boolean,
    val liveAccent: Color,
    val fourAccent: Color,
    val sixAccent: Color,
    val wicketAccent: Color,
    val upcomingAccent: Color,
    val glassSurface: Color,
    val glassElevated: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val subtleDivider: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color
)

val LocalHowzatColors = staticCompositionLocalOf {
    HowzatExtraColors(
        isDark = true,
        liveAccent = LiveEmerald,
        fourAccent = FourSky,
        sixAccent = SixAmber,
        wicketAccent = WicketCoral,
        upcomingAccent = UpcomingViolet,
        glassSurface = ObsidianGlassTint,
        glassElevated = Color(0x2BFFFFFF),
        glassBorderTop = Color(0x55FFFFFF),
        glassBorderBottom = Color(0x14FFFFFF),
        subtleDivider = Color(0x1FFFFFFF),
        inkPrimary = InkLightPrimary,
        inkSecondary = InkLightSecondary,
        inkTertiary = InkLightTertiary
    )
}

private val StadiumNightScheme = darkColorScheme(
    primary = LiveEmerald,
    onPrimary = ObsidianBase,
    primaryContainer = Color(0xFF0A3A2A),
    onPrimaryContainer = Color(0xFF9DF7D2),
    secondary = FourSky,
    onSecondary = ObsidianBase,
    tertiary = SixAmber,
    onTertiary = ObsidianBase,
    error = WicketCoral,
    onError = Color.White,
    background = ObsidianBase,
    onBackground = InkLightPrimary,
    surface = ObsidianSurface,
    onSurface = InkLightPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = InkLightSecondary,
    outline = Color(0x33FFFFFF)
)

private val FrostedDaylightScheme = lightColorScheme(
    primary = LiveEmeraldDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC8F5E0),
    onPrimaryContainer = Color(0xFF043B23),
    secondary = FourSkyDeep,
    onSecondary = Color.White,
    tertiary = SixAmberDeep,
    onTertiary = Color.White,
    error = WicketCoralDeep,
    onError = Color.White,
    background = AlabasterBase,
    onBackground = InkDarkPrimary,
    surface = AlabasterSurface,
    onSurface = InkDarkPrimary,
    surfaceVariant = Color(0xFFE0EBE6),
    onSurfaceVariant = InkDarkSecondary,
    outline = Color(0x220B1220)
)

val HowzatShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun HowzatTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val colorScheme = if (isDark) StadiumNightScheme else FrostedDaylightScheme
    val extras = if (isDark) {
        HowzatExtraColors(
            isDark = true,
            liveAccent = LiveEmerald,
            fourAccent = FourSky,
            sixAccent = SixAmber,
            wicketAccent = WicketCoral,
            upcomingAccent = UpcomingViolet,
            glassSurface = Color(0x1EFFFFFF),
            glassElevated = Color(0x2EFFFFFF),
            glassBorderTop = Color(0x5AFFFFFF),
            glassBorderBottom = Color(0x14FFFFFF),
            subtleDivider = Color(0x1EFFFFFF),
            inkPrimary = InkLightPrimary,
            inkSecondary = InkLightSecondary,
            inkTertiary = InkLightTertiary
        )
    } else {
        HowzatExtraColors(
            isDark = false,
            liveAccent = LiveEmeraldDark,
            fourAccent = FourSkyDeep,
            sixAccent = SixAmberDeep,
            wicketAccent = WicketCoralDeep,
            upcomingAccent = UpcomingVioletDeep,
            glassSurface = Color(0xB8FFFFFF),
            glassElevated = Color(0xDCFFFFFF),
            glassBorderTop = Color(0xF5FFFFFF),
            glassBorderBottom = Color(0x550B1220),
            subtleDivider = Color(0x140B1220),
            inkPrimary = InkDarkPrimary,
            inkSecondary = InkDarkSecondary,
            inkTertiary = InkDarkTertiary
        )
    }

    CompositionLocalProvider(LocalHowzatColors provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = HowzatTypography,
            shapes = HowzatShapes,
            content = content
        )
    }
}

/**
 * Animated ambient stadium mesh behind all Liquid Glass surfaces so refraction,
 * specular highlights, and frosted translucency always feel alive and reactive.
 */
@Composable
fun StadiumAmbientBackground(
    modifier: Modifier = Modifier,
    accentColor: Color = LocalHowzatColors.current.liveAccent,
    secondaryAccent: Color = LocalHowzatColors.current.fourAccent,
    content: @Composable () -> Unit
) {
    val extras = LocalHowzatColors.current
    val infiniteTransition = rememberInfiniteTransition(label = "ambientMesh")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "meshPhase"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Base stadium canvas
            drawRect(
                brush = Brush.verticalGradient(
                    colors = if (extras.isDark) {
                        listOf(Color(0xFF050911), Color(0xFF0A1322), Color(0xFF070B14))
                    } else {
                        listOf(Color(0xFFE7F2EC), Color(0xFFF3F7F5), Color(0xFFE5EEF5))
                    }
                )
            )

            // Breathing emerald/primary orb (top-left floodlight)
            val orb1 = Offset(
                x = w * (0.20f + 0.14f * cos(phase)),
                y = h * (0.14f + 0.08f * sin(phase))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = if (extras.isDark) 0.24f else 0.18f),
                        Color.Transparent
                    ),
                    center = orb1,
                    radius = w * 0.85f
                ),
                radius = w * 0.85f,
                center = orb1
            )

            // Breathing secondary sky/blue orb (mid-right floodlight)
            val orb2 = Offset(
                x = w * (0.86f + 0.10f * sin(phase + 1.4f)),
                y = h * (0.42f + 0.12f * cos(phase + 0.8f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        secondaryAccent.copy(alpha = if (extras.isDark) 0.18f else 0.14f),
                        Color.Transparent
                    ),
                    center = orb2,
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = orb2
            )

            // Warm subtle amber bottom-left glow
            val orb3 = Offset(
                x = w * (0.22f + 0.12f * sin(phase + 2.8f)),
                y = h * (0.84f + 0.06f * cos(phase + 2.0f))
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        extras.sixAccent.copy(alpha = if (extras.isDark) 0.12f else 0.10f),
                        Color.Transparent
                    ),
                    center = orb3,
                    radius = w * 0.70f
                ),
                radius = w * 0.70f,
                center = orb3
            )
        }
        content()
    }
}
