package com.howzat.cricket.ui.glass

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

/**
 * Ported from Rahkeen/MaterialGlass (m3e × LG):
 * Optical parameters for the bevel-extruded AGSL liquid glass shader.
 */
data class GlassAppearance(
    val bevelWidth: Dp = 20.dp,
    val extrusion: Dp = 6.dp,
    val strength: Float = 100f,
    val aberration: Float = 32f,
    val blurRadius: Dp = 2.dp
) {
    /**
     * Scales bevel width and extrusion proportionally to a glass piece's height
     * using MaterialGlass's tuned anchor points.
     */
    fun sizedFor(height: Dp): GlassAppearance {
        val anchors = SizedAnchors
        val (lo, hi) = when {
            height <= anchors.first().first -> {
                return copy(
                    bevelWidth = anchors.first().second,
                    extrusion = anchors.first().third
                )
            }
            height >= anchors.last().first -> anchors[anchors.size - 2] to anchors.last()
            else -> anchors.zipWithNext().first { (_, b) -> height <= b.first }
        }
        val t = (height - lo.first) / (hi.first - lo.first)
        return copy(
            bevelWidth = lerp(lo.second, hi.second, t),
            extrusion = lerp(lo.third, hi.third, t)
        )
    }

    companion object {
        const val TintAlpha = 0.75f

        private val SizedAnchors = listOf(
            Triple(32.dp, 6.dp, 2.5.dp),
            Triple(40.dp, 8.dp, 3.dp),
            Triple(56.dp, 12.dp, 4.dp),
            Triple(96.dp, 20.dp, 6.dp)
        )
    }
}
