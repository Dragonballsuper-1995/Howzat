package com.howzat.cricket.ui.theme

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
        subtleDivider = Color(0x1FFFFFFF),
        inkPrimary = InkLightPrimary,
        inkSecondary = InkLightSecondary,
        inkTertiary = InkLightTertiary
    )
}

/**
 * Single cohesive Material 3 Expressive color family (emerald-pitch seed),
 * matching Rahkeen/MaterialGlass's rule:
 * "containerColor becomes the glass tint at ~75% alpha; primary is the accent."
 */
private val StadiumNightScheme = darkColorScheme(
    primary = Color(0xFF16E39A),
    onPrimary = Color(0xFF003823),
    primaryContainer = Color(0xFF0B3B2B),
    onPrimaryContainer = Color(0xFFA6F9D8),
    secondary = Color(0xFF38BDF8),
    onSecondary = Color(0xFF00354A),
    tertiary = Color(0xFFFFB830),
    onTertiary = Color(0xFF422C00),
    error = Color(0xFFFF4D6D),
    onError = Color.White,
    background = Color(0xFF070C13),
    onBackground = Color(0xFFF1F5F9),
    surface = Color(0xFF0A111B),
    onSurface = Color(0xFFF1F5F9),
    surfaceContainer = Color(0xFF111A26),
    surfaceContainerHigh = Color(0xFF162131),
    surfaceContainerHighest = Color(0xFF1E2B3E),
    surfaceVariant = Color(0xFF1A2535),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0x33FFFFFF)
)

private val FrostedDaylightScheme = lightColorScheme(
    primary = Color(0xFF0A8754),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC2F2DA),
    onPrimaryContainer = Color(0xFF033821),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    error = Color(0xFFBE123C),
    onError = Color.White,
    background = Color(0xFFF0F6F3),
    onBackground = Color(0xFF0B1220),
    surface = Color(0xFFF5FAF7),
    onSurface = Color(0xFF0B1220),
    surfaceContainer = Color(0xFFE7F0EC),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFDBE6E1),
    surfaceVariant = Color(0xFFE0EBE6),
    onSurfaceVariant = Color(0xFF334155),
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

    val target = if (isDark) StadiumNightScheme else FrostedDaylightScheme
    val animSpec = tween<Color>(durationMillis = 360)

    // Animate every color role when switching themes (MaterialGlass rule)
    val animatedScheme = target.copy(
        primary = animateColorAsState(target.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        background = animateColorAsState(target.background, animSpec, label = "background").value,
        surface = animateColorAsState(target.surface, animSpec, label = "surface").value,
        surfaceContainer = animateColorAsState(target.surfaceContainer, animSpec, label = "surfaceContainer").value,
        surfaceContainerHigh = animateColorAsState(target.surfaceContainerHigh, animSpec, label = "surfaceContainerHigh").value,
        onBackground = animateColorAsState(target.onBackground, animSpec, label = "onBackground").value,
        onSurface = animateColorAsState(target.onSurface, animSpec, label = "onSurface").value
    )

    val extras = if (isDark) {
        HowzatExtraColors(
            isDark = true,
            liveAccent = LiveEmerald,
            fourAccent = FourSky,
            sixAccent = SixAmber,
            wicketAccent = WicketCoral,
            upcomingAccent = UpcomingViolet,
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
            subtleDivider = Color(0x160B1220),
            inkPrimary = InkDarkPrimary,
            inkSecondary = InkDarkSecondary,
            inkTertiary = InkDarkTertiary
        )
    }

    CompositionLocalProvider(LocalHowzatColors provides extras) {
        MaterialTheme(
            colorScheme = animatedScheme,
            typography = HowzatTypography,
            shapes = HowzatShapes,
            content = content
        )
    }
}

/**
 * Signature MaterialGlass dot-grid backdrop (24dp spacing) so users clearly see
 * the floating Liquid Glass controls refract & bend the surface beneath them.
 */
@Composable
fun StadiumDotGridBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val bgColor = MaterialTheme.colorScheme.background
    val dotColor = MaterialTheme.colorScheme.primary.copy(alpha = if (LocalHowzatColors.current.isDark) 0.14f else 0.12f)

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = bgColor)
            val spacing = 24.dp.toPx()
            val radius = 1.6.dp.toPx()
            var y = spacing / 2f
            while (y < size.height) {
                var x = spacing / 2f
                while (x < size.width) {
                    drawCircle(color = dotColor, radius = radius, center = Offset(x, y))
                    x += spacing
                }
                y += spacing
            }
        }
        content()
    }
}
