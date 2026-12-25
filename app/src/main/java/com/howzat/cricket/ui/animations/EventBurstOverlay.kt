package com.howzat.cricket.ui.animations

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.ui.glass.liquidGlass
import com.howzat.cricket.ui.theme.HowzatMotion
import com.howzat.cricket.ui.theme.LocalHowzatColors
import kotlinx.coroutines.delay

/**
 * Dynamic glass pulse burst + celebratory pill + haptic feedback on FOUR, SIX, or WICKET.
 */
@Composable
fun EventBurstOverlay(
    event: BallEvent?,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val extras = LocalHowzatColors.current
    var visibleEvent by remember { mutableStateOf<BallEvent?>(null) }
    val rippleProgress = remember { Animatable(0f) }

    LaunchedEffect(event?.id) {
        if (event != null && event.outcome in setOf(
                BallOutcomeType.FOUR,
                BallOutcomeType.SIX,
                BallOutcomeType.WICKET
            )
        ) {
            visibleEvent = event
            view.performHapticFeedback(HapticFeedbackConstants.CONTEXT_CLICK)
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, animationSpec = tween(durationMillis = 850))
            delay(1300L)
            visibleEvent = null
        }
    }

    val active = visibleEvent
    val burstColor = when (active?.outcome) {
        BallOutcomeType.FOUR -> extras.fourAccent
        BallOutcomeType.SIX -> extras.sixAccent
        BallOutcomeType.WICKET -> extras.wicketAccent
        else -> extras.liveAccent
    }
    val burstLabel = when (active?.outcome) {
        BallOutcomeType.FOUR -> "FOUR!  ✦"
        BallOutcomeType.SIX -> "MAXIMUM SIX!  ★"
        BallOutcomeType.WICKET -> "WICKET!  ⚡"
        else -> ""
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        if (active != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val p = rippleProgress.value
                val radius = size.maxDimension * (0.12f + p * 0.52f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            burstColor.copy(alpha = (1f - p) * 0.28f),
                            Color.Transparent
                        ),
                        radius = radius
                    ),
                    radius = radius
                )
            }
        }

        AnimatedVisibility(
            visible = active != null,
            enter = scaleIn(animationSpec = HowzatMotion.bouncy()) + fadeIn(),
            exit = scaleOut(targetScale = 0.85f) + fadeOut(),
            modifier = Modifier.padding(top = 84.dp)
        ) {
            Box(
                modifier = Modifier
                    .liquidGlass(
                        cornerRadius = 99.dp,
                        elevated = true,
                        accentGlow = burstColor,
                        tintColor = burstColor.copy(alpha = if (extras.isDark) 0.34f else 0.24f),
                        highlightStrength = 1.3f
                    )
                    .padding(horizontal = 24.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = burstLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.4.sp
                    ),
                    color = if (extras.isDark) Color.White else extras.inkPrimary
                )
            }
        }
    }
}
