package com.howzat.cricket.ui.glass

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch

/**
 * Exact press geometry and physics from Rahkeen/MaterialGlass:
 * - No ripples; pressing is shown by the glass morphing & scaling.
 * - Uniform 1.12x scale growth on press.
 * - Stepped pressed corner radii (8/12/16/20/24dp at 32/40/56-64/96/136dp).
 * - 0.75 press-release threshold so quick taps always play almost the full bump.
 * - Actor / reactor spring pair so neighbors squish & shove smoothly.
 */
object PressShape {
    const val Scale = 1.12f
    const val ReleaseThreshold = 0.75f

    private val CornerSteps = listOf(
        32.dp to 8.dp,
        40.dp to 12.dp,
        56.dp to 16.dp,
        64.dp to 16.dp,
        96.dp to 20.dp,
        136.dp to 24.dp
    )

    fun scale(press: Float): Float = 1f + press.coerceAtLeast(0f) * (Scale - 1f)

    fun growth(length: Float): Float = length * (Scale - 1f)

    fun corner(height: Dp): Dp {
        if (height <= CornerSteps.first().first) return CornerSteps.first().second
        for (i in 1 until CornerSteps.size) {
            val (h1, c1) = CornerSteps[i]
            if (height <= h1) {
                val (h0, c0) = CornerSteps[i - 1]
                return lerp(c0, c1, (height - h0) / (h1 - h0))
            }
        }
        return CornerSteps.last().second
    }

    /** Actor press growth spring: slow spatial feel. */
    fun <T> actorSpring(): androidx.compose.animation.core.FiniteAnimationSpec<T> = spring(
        dampingRatio = 0.80f,
        stiffness = 260f
    )

    /** Reactor neighbor shove spring: bouncy low stiffness (MaterialGlass spec). */
    fun reactorSpring(): androidx.compose.animation.core.FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.45f,
        stiffness = 60f
    )

    /** Fast spatial corner morph spring so shape changes faster than size. */
    fun cornerSpring(): androidx.compose.animation.core.FiniteAnimationSpec<Dp> = spring(
        dampingRatio = 0.88f,
        stiffness = 780f
    )

    /** Low bouncy, very low stiffness expansion spring (going out). */
    fun expandOutSpring(): androidx.compose.animation.core.FiniteAnimationSpec<Float> = spring(
        dampingRatio = 0.65f,
        stiffness = 110f,
        visibilityThreshold = 0.0001f
    )

    /** No-bounce, very low stiffness collapse spring (coming in). */
    fun collapseInSpring(): androidx.compose.animation.core.FiniteAnimationSpec<Float> = spring(
        dampingRatio = 1.0f,
        stiffness = 110f,
        visibilityThreshold = 0.0001f
    )
}

@Composable
fun PressSpring(
    interactionSource: MutableInteractionSource,
    press: Animatable<Float, *>,
    spatialSpec: AnimationSpec<Float> = PressShape.actorSpring(),
    shove: Animatable<Float, *>? = null,
    shoveSpec: AnimationSpec<Float> = PressShape.reactorSpring()
) {
    LaunchedEffect(interactionSource, press) {
        interactionSource.interactions
            .scan(emptySet<PressInteraction.Press>()) { presses, interaction ->
                when (interaction) {
                    is PressInteraction.Press -> presses + interaction
                    is PressInteraction.Release -> presses - interaction.press
                    is PressInteraction.Cancel -> presses - interaction.press
                    else -> presses
                }
            }
            .map { it.isNotEmpty() }
            .distinctUntilChanged()
            .collectLatest { isPressed ->
                if (isPressed) {
                    launch { press.animateTo(1f, spatialSpec) }
                    if (shove != null) launch { shove.animateTo(1f, shoveSpec) }
                } else {
                    snapshotFlow { press.value }.first { it >= PressShape.ReleaseThreshold }
                    if (shove != null) launch { shove.animateTo(0f, shoveSpec) }
                    press.animateTo(0f, spatialSpec)
                }
            }
    }
}
