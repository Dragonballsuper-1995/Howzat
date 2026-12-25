package com.howzat.cricket.ui.theme

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.SpringSpec
import androidx.compose.animation.core.spring
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset

/**
 * Shared Material 3 Expressive spring physics tokens inspired by Rahkeen/MaterialGlass docs/motion.md.
 */
object HowzatMotion {
    fun <T> bouncy(): SpringSpec<T> = spring(
        dampingRatio = 0.62f,
        stiffness = Spring.StiffnessMediumLow
    )

    fun <T> snappy(): SpringSpec<T> = spring(
        dampingRatio = 0.78f,
        stiffness = Spring.StiffnessMedium
    )

    fun <T> gentle(): SpringSpec<T> = spring(
        dampingRatio = 0.90f,
        stiffness = Spring.StiffnessLow
    )

    val pillSpring: SpringSpec<Dp> = spring(
        dampingRatio = 0.70f,
        stiffness = Spring.StiffnessMedium
    )

    val offsetSpring: SpringSpec<IntOffset> = spring(
        dampingRatio = 0.74f,
        stiffness = Spring.StiffnessMediumLow
    )
}
