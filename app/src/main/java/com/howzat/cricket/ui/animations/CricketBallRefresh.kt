package com.howzat.cricket.ui.animations

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Custom vector cricket ball spinner for pull-to-refresh and live sync indicators.
 */
@Composable
fun CricketBallIndicator(
    isSpinning: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 28.dp,
    pullFraction: Float = 1f
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cricketBallSpin")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 750, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ballRotation"
    )

    val angle = if (isSpinning) spinAngle else pullFraction * 260f

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val r = this.size.minDimension / 2f
            val c = Offset(r, r)

            rotate(degrees = angle, pivot = c) {
                // Glossy crimson leather cricket ball
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFB7185), Color(0xFFE11D48), Color(0xFF881337)),
                        center = Offset(r * 0.72f, r * 0.65f),
                        radius = r * 1.25f
                    ),
                    radius = r
                )

                // White seam
                drawLine(
                    color = Color.White.copy(alpha = 0.92f),
                    start = Offset(r * 0.32f, r * 1.68f),
                    end = Offset(r * 1.68f, r * 0.32f),
                    strokeWidth = r * 0.14f,
                    cap = StrokeCap.Round
                )

                // Subtle seam stitches
                for (i in 0..4) {
                    val t = 0.25f + i * 0.125f
                    val sx = r * (0.2f + t * 1.55f)
                    val sy = r * (1.8f - t * 1.55f)
                    drawLine(
                        color = Color(0xFFFFE4E6),
                        start = Offset(sx - r * 0.12f, sy - r * 0.12f),
                        end = Offset(sx + r * 0.12f, sy + r * 0.12f),
                        strokeWidth = r * 0.08f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }
    }
}
