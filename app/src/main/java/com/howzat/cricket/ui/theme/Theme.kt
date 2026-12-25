package com.howzat.cricket.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

enum class AccentPalette(
    val displayName: String,
    val darkPrimary: Color,
    val darkContainer: Color,
    val darkOnContainer: Color,
    val lightPrimary: Color,
    val lightContainer: Color,
    val lightOnContainer: Color
) {
    COBALT(
        displayName = "Cobalt",
        darkPrimary = Color(0xFF4F8EF7),
        darkContainer = Color(0xFF1A2942),
        darkOnContainer = Color(0xFFD6E6FF),
        lightPrimary = Color(0xFF1D4ED8),
        lightContainer = Color(0xFFDBEAFE),
        lightOnContainer = Color(0xFF1E3A8A)
    ),
    CRIMSON(
        displayName = "Crimson",
        darkPrimary = Color(0xFFF43F5E),
        darkContainer = Color(0xFF3A1A24),
        darkOnContainer = Color(0xFFFFD8E0),
        lightPrimary = Color(0xFFBE123C),
        lightContainer = Color(0xFFFFE4E6),
        lightOnContainer = Color(0xFF881337)
    ),
    INDIGO(
        displayName = "Indigo",
        darkPrimary = Color(0xFF818CF8),
        darkContainer = Color(0xFF232544),
        darkOnContainer = Color(0xFFE0E7FF),
        lightPrimary = Color(0xFF4F46E5),
        lightContainer = Color(0xFFE0E7FF),
        lightOnContainer = Color(0xFF312E81)
    ),
    AMBER(
        displayName = "Amber",
        darkPrimary = Color(0xFFF59E0B),
        darkContainer = Color(0xFF362812),
        darkOnContainer = Color(0xFFFEF3C7),
        lightPrimary = Color(0xFFB45309),
        lightContainer = Color(0xFFFEF3C7),
        lightOnContainer = Color(0xFF78350F)
    )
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
    val cardBorder: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkTertiary: Color
)

val LocalHowzatColors = staticCompositionLocalOf {
    HowzatExtraColors(
        isDark = true,
        liveAccent = Color(0xFFEF4444),
        fourAccent = Color(0xFF3B82F6),
        sixAccent = Color(0xFFF59E0B),
        wicketAccent = Color(0xFFF43F5E),
        upcomingAccent = Color(0xFF94A3B8),
        subtleDivider = Color(0x18FFFFFF),
        cardBorder = Color(0x14FFFFFF),
        inkPrimary = Color(0xFFF3F5F8),
        inkSecondary = Color(0xFF9BA5B4),
        inkTertiary = Color(0xFF6B7688)
    )
}

val HowzatShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun HowzatTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.COBALT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val target = if (isDark) {
        darkColorScheme(
            primary = accentPalette.darkPrimary,
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = accentPalette.darkContainer,
            onPrimaryContainer = accentPalette.darkOnContainer,
            secondary = Color(0xFF94A3B8),
            onSecondary = Color(0xFF0D1117),
            tertiary = Color(0xFFF59E0B),
            onTertiary = Color(0xFF1A1200),
            error = Color(0xFFF43F5E),
            onError = Color.White,
            background = Color(0xFF0D1117),
            onBackground = Color(0xFFF3F5F8),
            surface = Color(0xFF11161F),
            onSurface = Color(0xFFF3F5F8),
            surfaceContainer = Color(0xFF141A24),
            surfaceContainerHigh = Color(0xFF181F2B),
            surfaceContainerHighest = Color(0xFF202938),
            surfaceVariant = Color(0xFF1E2634),
            onSurfaceVariant = Color(0xFF9BA5B4),
            outline = Color(0x24FFFFFF)
        )
    } else {
        lightColorScheme(
            primary = accentPalette.lightPrimary,
            onPrimary = Color.White,
            primaryContainer = accentPalette.lightContainer,
            onPrimaryContainer = accentPalette.lightOnContainer,
            secondary = Color(0xFF475569),
            onSecondary = Color.White,
            tertiary = Color(0xFFD97706),
            onTertiary = Color.White,
            error = Color(0xFFBE123C),
            onError = Color.White,
            background = Color(0xFFF5F7FA),
            onBackground = Color(0xFF111827),
            surface = Color(0xFFFFFFFF),
            onSurface = Color(0xFF111827),
            surfaceContainer = Color(0xFFEEF1F6),
            surfaceContainerHigh = Color(0xFFFFFFFF),
            surfaceContainerHighest = Color(0xFFE5E9F0),
            surfaceVariant = Color(0xFFEEF1F6),
            onSurfaceVariant = Color(0xFF4B5563),
            outline = Color(0x18111827)
        )
    }

    val anim = tween<Color>(durationMillis = 300)
    val animatedScheme = target.copy(
        primary = animateColorAsState(target.primary, anim, label = "p").value,
        primaryContainer = animateColorAsState(target.primaryContainer, anim, label = "pc").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, anim, label = "opc").value,
        background = animateColorAsState(target.background, anim, label = "bg").value,
        surface = animateColorAsState(target.surface, anim, label = "s").value,
        surfaceContainer = animateColorAsState(target.surfaceContainer, anim, label = "sc").value,
        surfaceContainerHigh = animateColorAsState(target.surfaceContainerHigh, anim, label = "sch").value,
        onBackground = animateColorAsState(target.onBackground, anim, label = "obg").value,
        onSurface = animateColorAsState(target.onSurface, anim, label = "os").value
    )

    val extras = if (isDark) {
        HowzatExtraColors(
            isDark = true,
            liveAccent = Color(0xFFEF4444), // Classic broadcast red LIVE indicator
            fourAccent = Color(0xFF3B82F6),
            sixAccent = Color(0xFFF59E0B),
            wicketAccent = Color(0xFFF43F5E),
            upcomingAccent = accentPalette.darkPrimary,
            subtleDivider = Color(0x14FFFFFF),
            cardBorder = Color(0x12FFFFFF),
            inkPrimary = Color(0xFFF3F5F8),
            inkSecondary = Color(0xFF9BA5B4),
            inkTertiary = Color(0xFF6B7688)
        )
    } else {
        HowzatExtraColors(
            isDark = false,
            liveAccent = Color(0xFFDC2626),
            fourAccent = Color(0xFF2563EB),
            sixAccent = Color(0xFFD97706),
            wicketAccent = Color(0xFFBE123C),
            upcomingAccent = accentPalette.lightPrimary,
            subtleDivider = Color(0x12111827),
            cardBorder = Color(0x14111827),
            inkPrimary = Color(0xFF111827),
            inkSecondary = Color(0xFF4B5563),
            inkTertiary = Color(0xFF6B7280)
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
 * Clean, refined broadcast gradient canvas — replaces the old dot grid with calm editorial depth.
 */
@Composable
fun BroadcastCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val isDark = LocalHowzatColors.current.isDark
    val primary = MaterialTheme.colorScheme.primary
    val bgBrush = if (isDark) {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF0D1117),
                Color(0xFF101520),
                Color(0xFF0C1016)
            )
        )
    } else {
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFFF4F6FA),
                Color(0xFFF7F8FB),
                Color(0xFFEDF1F7)
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
    ) {
        // Subtle top ambient wash tinted by chosen accent palette
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            primary.copy(alpha = if (isDark) 0.09f else 0.07f),
                            Color.Transparent
                        ),
                        radius = 900f
                    )
                )
        )
        content()
    }
}
