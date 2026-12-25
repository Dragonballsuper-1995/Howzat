package com.howzat.cricket.ui.animations

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.howzat.cricket.data.model.Innings
import com.howzat.cricket.ui.theme.LocalHowzatColors

/**
 * Animated Canvas Worm / Momentum comparison chart comparing innings cumulative runs over overs
 * with glowing wicket markers.
 */
@Composable
fun MomentumWormChart(
    innings: List<Innings>,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val progress = remember { Animatable(0f) }

    LaunchedEffect(innings.map { it.wormPoints.size }) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 800))
    }

    val lineColors = listOf(extras.fourAccent, extras.liveAccent)

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            innings.take(2).forEachIndexed { idx, inn ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(lineColors.getOrElse(idx) { extras.liveAccent })
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "${inn.teamCode}  ${inn.runs}/${inn.wickets}",
                        style = MaterialTheme.typography.labelLarge,
                        color = extras.inkPrimary
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(extras.wicketAccent)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "Wicket",
                    style = MaterialTheme.typography.labelSmall,
                    color = extras.inkTertiary
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            val allPoints = innings.flatMap { it.wormPoints }
            if (allPoints.isEmpty()) return@Canvas

            val maxOver = (allPoints.maxOfOrNull { it.over } ?: 20f).coerceAtLeast(1f)
            val maxRuns = (allPoints.maxOfOrNull { it.cumulativeRuns } ?: 100).coerceAtLeast(20).toFloat()

            val leftPad = 12f
            val rightPad = 12f
            val topPad = 14f
            val bottomPad = 18f
            val chartW = size.width - leftPad - rightPad
            val chartH = size.height - topPad - bottomPad

            // Subtle horizontal gridlines
            for (i in 0..4) {
                val y = topPad + chartH * (i / 4f)
                drawLine(
                    color = extras.subtleDivider,
                    start = Offset(leftPad, y),
                    end = Offset(size.width - rightPad, y),
                    strokeWidth = 1.5f
                )
            }

            innings.take(2).forEachIndexed { idx, inn ->
                val pts = inn.wormPoints
                if (pts.isEmpty()) return@forEachIndexed
                val visibleCount = ((pts.size * progress.value).toInt()).coerceAtLeast(1)
                val color = lineColors.getOrElse(idx) { extras.liveAccent }

                val path = Path()
                val fillPath = Path()

                for (i in 0 until visibleCount) {
                    val p = pts[i]
                    val x = leftPad + (p.over / maxOver) * chartW
                    val y = topPad + chartH - (p.cumulativeRuns / maxRuns) * chartH
                    if (i == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, topPad + chartH)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    if (i == visibleCount - 1) {
                        fillPath.lineTo(x, topPad + chartH)
                        fillPath.close()
                    }
                }

                drawPath(
                    path = fillPath,
                    brush = Brush.verticalGradient(
                        colors = listOf(color.copy(alpha = 0.22f), Color.Transparent),
                        startY = topPad,
                        endY = topPad + chartH
                    )
                )

                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )

                // Wicket dots
                for (i in 0 until visibleCount) {
                    val p = pts[i]
                    if (p.isWicket) {
                        val x = leftPad + (p.over / maxOver) * chartW
                        val y = topPad + chartH - (p.cumulativeRuns / maxRuns) * chartH
                        drawCircle(color = extras.wicketAccent, radius = 10f, center = Offset(x, y))
                        drawCircle(color = Color.White, radius = 4f, center = Offset(x, y))
                    }
                }
            }
        }
    }
}
