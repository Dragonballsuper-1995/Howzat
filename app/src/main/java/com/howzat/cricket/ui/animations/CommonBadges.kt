package com.howzat.cricket.ui.animations

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.howzat.cricket.data.model.BallEvent
import com.howzat.cricket.data.model.BallOutcomeType
import com.howzat.cricket.data.model.MatchStatus
import com.howzat.cricket.data.model.Team
import com.howzat.cricket.ui.theme.LocalHowzatColors

@Composable
fun LiveStatusBadge(
    status: MatchStatus,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val pulse = rememberInfiniteTransition(label = "livePulse")
    val alpha by pulse.animateFloat(
        initialValue = 1f,
        targetValue = 0.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val badgeColor = when (status) {
        MatchStatus.LIVE -> extras.liveAccent
        MatchStatus.UPCOMING -> extras.upcomingAccent
        MatchStatus.COMPLETED -> extras.inkTertiary
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(99.dp))
            .background(badgeColor.copy(alpha = if (extras.isDark) 0.18f else 0.14f))
            .border(1.dp, badgeColor.copy(alpha = 0.45f), RoundedCornerShape(99.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (status == MatchStatus.LIVE) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .graphicsLayer { this.alpha = alpha }
                    .clip(CircleShape)
                    .background(badgeColor)
            )
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = status.badge,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Black,
                letterSpacing = 0.8.sp
            ),
            color = badgeColor
        )
    }
}

@Composable
fun TeamBadgeOrb(
    team: Team,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val primary = Color(team.primaryColorHex)
    val secondary = Color(team.secondaryColorHex)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(primary, secondary.copy(alpha = 0.85f))
                )
            )
            .border(1.5.dp, Color.White.copy(alpha = 0.55f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = team.code.take(3),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = if (size >= 44.dp) 11.sp else 9.sp,
                fontWeight = FontWeight.Black
            ),
            color = Color.White,
            maxLines = 1
        )
    }
}

@Composable
fun OverBallPills(
    balls: List<BallEvent>,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        balls.takeLast(6).forEach { ball ->
            val bgColor = when (ball.outcome) {
                BallOutcomeType.FOUR -> extras.fourAccent
                BallOutcomeType.SIX -> extras.sixAccent
                BallOutcomeType.WICKET -> extras.wicketAccent
                BallOutcomeType.DOT -> extras.subtleDivider
                BallOutcomeType.WIDE, BallOutcomeType.NO_BALL -> extras.upcomingAccent.copy(alpha = 0.35f)
                BallOutcomeType.RUN -> extras.liveAccent.copy(alpha = 0.24f)
            }
            val fgColor = when (ball.outcome) {
                BallOutcomeType.FOUR, BallOutcomeType.SIX, BallOutcomeType.WICKET -> Color.White
                else -> extras.inkPrimary
            }
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ball.shortLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                    color = fgColor,
                    maxLines = 1
                )
            }
        }
    }
}
