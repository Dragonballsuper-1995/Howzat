package com.howzat.cricket.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.howzat.cricket.ui.theme.HowzatMotion
import com.howzat.cricket.ui.theme.LocalHowzatColors

/**
 * Press-squish Material 3 Expressive × Liquid Glass card.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    elevated: Boolean = false,
    accentGlow: Color? = null,
    tintColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = HowzatMotion.snappy(),
        label = "glassCardScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlass(
                cornerRadius = cornerRadius,
                tintColor = tintColor,
                elevated = elevated,
                accentGlow = accentGlow
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else {
                    Modifier
                }
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * Interactive Hero card that gently tilts in 3D and shifts its liquid glass specular light
 * underneath the user's finger.
 */
@Composable
fun GlassTiltCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 30.dp,
    accentGlow: Color? = null,
    teamColorStart: Color,
    teamColorEnd: Color,
    onClick: () -> Unit,
    contentPadding: Dp = 18.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val extras = LocalHowzatColors.current
    var pressOffset by remember { mutableStateOf<Offset?>(null) }
    var isPressed by remember { mutableStateOf(false) }

    val rotX by animateFloatAsState(
        targetValue = if (isPressed) ((pressOffset?.y ?: 0.5f) - 0.5f) * -6f else 0f,
        animationSpec = HowzatMotion.snappy(),
        label = "tiltX"
    )
    val rotY by animateFloatAsState(
        targetValue = if (isPressed) ((pressOffset?.x ?: 0.5f) - 0.5f) * 6f else 0f,
        animationSpec = HowzatMotion.snappy(),
        label = "tiltY"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = HowzatMotion.bouncy(),
        label = "tiltScale"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationX = rotX
                rotationY = rotY
                scaleX = scale
                scaleY = scale
                cameraDistance = 14f * density
            }
            .liquidGlass(
                cornerRadius = cornerRadius,
                elevated = true,
                accentGlow = accentGlow,
                highlightStrength = if (isPressed) 1.25f else 0.95f
            )
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        teamColorStart.copy(alpha = if (extras.isDark) 0.26f else 0.16f),
                        Color.Transparent,
                        teamColorEnd.copy(alpha = if (extras.isDark) 0.22f else 0.14f)
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            )
            .pointerInput(onClick) {
                detectTapGestures(
                    onPress = { pos ->
                        pressOffset = Offset(
                            x = (pos.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                            y = (pos.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                        )
                        isPressed = true
                        val released = tryAwaitRelease()
                        isPressed = false
                        pressOffset = null
                        if (released) {
                            // handled by onTap
                        }
                    },
                    onTap = { onClick() }
                )
            }
            .padding(contentPadding),
        content = content
    )
}

/**
 * Connected liquid-glass segmented toggle group inspired by MaterialGlass GlassButtonGroup.
 */
@Composable
fun GlassButtonGroup(
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val extras = LocalHowzatColors.current
    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .liquidGlass(cornerRadius = height / 2, elevated = false)
            .padding(4.dp)
    ) {
        val segmentWidth = maxWidth / options.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = HowzatMotion.pillSpring,
            label = "segmentOffset"
        )

        // Sliding liquid glass droplet indicator
        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(height / 2))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            extras.liveAccent.copy(alpha = if (extras.isDark) 0.34f else 0.22f),
                            extras.liveAccent.copy(alpha = if (extras.isDark) 0.18f else 0.12f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, label ->
                val isSelected = index == selectedIndex
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        if (extras.isDark) Color.White else extras.inkPrimary
                    } else {
                        extras.inkSecondary
                    },
                    label = "segmentTextColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(height / 2))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelected(index) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold
                        ),
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

data class FloatingNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0
)

/**
 * Floating bottom pill toolbar inspired by MaterialGlass GlassHorizontalFloatingToolbar.
 */
@Composable
fun GlassFloatingToolbar(
    items: List<FloatingNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val extras = LocalHowzatColors.current
    val selectedIndex = items.indexOfFirst { it.route == selectedRoute }.coerceAtLeast(0)

    BoxWithConstraints(
        modifier = modifier
            .height(66.dp)
            .liquidGlass(
                cornerRadius = 33.dp,
                elevated = true,
                highlightStrength = 1.05f
            )
            .padding(6.dp)
    ) {
        val segmentWidth = maxWidth / items.size.coerceAtLeast(1)
        val indicatorOffset by animateDpAsState(
            targetValue = segmentWidth * selectedIndex,
            animationSpec = HowzatMotion.bouncy(),
            label = "navPillOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(28.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            extras.liveAccent.copy(alpha = if (extras.isDark) 0.30f else 0.22f),
                            extras.liveAccent.copy(alpha = if (extras.isDark) 0.14f else 0.10f)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val isSelected = item.route == selectedRoute
                val tint by animateColorAsState(
                    targetValue = if (isSelected) extras.liveAccent else extras.inkSecondary,
                    label = "navItemTint"
                )
                val iconScale by animateFloatAsState(
                    targetValue = if (isSelected) 1.08f else 1f,
                    animationSpec = HowzatMotion.bouncy(),
                    label = "navIconScale"
                )

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(28.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(item.route) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = tint,
                            modifier = Modifier
                                .size(22.dp)
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
                                }
                        )
                        if (item.badgeCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 5.dp, y = (-3).dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(extras.wicketAccent)
                            )
                        }
                    }
                    if (isSelected) {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (extras.isDark) Color.White else extras.inkPrimary,
                            modifier = Modifier.padding(start = 6.dp),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

/**
 * Springy circular Liquid Glass icon button.
 */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    tint: Color = LocalHowzatColors.current.inkPrimary,
    accentGlow: Color? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1f,
        animationSpec = HowzatMotion.bouncy(),
        label = "iconBtnScale"
    )

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .liquidGlass(
                cornerRadius = size / 2,
                elevated = false,
                accentGlow = accentGlow
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}
