package com.howzat.cricket.ui.animations

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import com.howzat.cricket.ui.theme.HowzatMotion

/**
 * Rolling odometer-style score display where each digit animates vertically with spring physics.
 */
@Composable
fun OdometerScoreText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = MaterialTheme.typography.displayMedium,
    color: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        text.forEachIndexed { index, ch ->
            AnimatedContent(
                targetState = ch,
                transitionSpec = {
                    if (targetState > initialState) {
                        (slideInVertically(animationSpec = HowzatMotion.snappy()) { it } + fadeIn())
                            .togetherWith(slideOutVertically(animationSpec = HowzatMotion.snappy()) { -it } + fadeOut())
                    } else {
                        (slideInVertically(animationSpec = HowzatMotion.snappy()) { -it } + fadeIn())
                            .togetherWith(slideOutVertically(animationSpec = HowzatMotion.snappy()) { it } + fadeOut())
                    }
                },
                label = "digit_$index"
            ) { targetChar ->
                Text(
                    text = targetChar.toString(),
                    style = style,
                    color = color
                )
            }
        }
    }
}
