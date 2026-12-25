package com.howzat.cricket.ui.glass

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.howzat.cricket.ui.theme.LocalHowzatColors

/**
 * Tonal Material 3 Expressive surface for SCROLLING content.
 * Per Rahkeen/MaterialGlass docs/appearance.md:
 * "Glass floats above content. Put it only on the fixed, floating layer, never on content that scrolls."
 */
@Composable
fun ExpressiveContentCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 26.dp,
    accentBorder: Color? = null,
    containerColor: Color? = null,
    onClick: (() -> Unit)? = null,
    contentPadding: Dp = 16.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val extras = LocalHowzatColors.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.975f else 1f,
        animationSpec = PressShape.actorSpring(),
        label = "contentCardScale"
    )
    val shape = RoundedCornerShape(cornerRadius)
    val bg = containerColor ?: MaterialTheme.colorScheme.surfaceContainerHigh

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(bg, shape)
            .border(
                border = BorderStroke(
                    width = if (accentBorder != null) 1.5.dp else 1.dp,
                    color = accentBorder?.copy(alpha = 0.55f) ?: extras.subtleDivider
                ),
                shape = shape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding),
        content = content
    )
}

/**
 * MaterialGlass connected Button Group:
 * - Single Material color family (primaryContainer @ 75% alpha at rest, primary when selected).
 * - Each button squishes to PressShape.corner(height) and scales 1.12x on press — NO ripples!
 */
@Composable
fun MaterialGlassButtonGroup(
    groupId: String,
    options: List<String>,
    selectedIndex: Int,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    height: Dp = 44.dp
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier.height(height),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val interactionSource = remember { MutableInteractionSource() }
            val press = remember { Animatable(0f) }
            PressSpring(interactionSource, press)

            val restCorner = if (selected) height / 2 else 14.dp
            val pressedCorner = PressShape.corner(height)
            val isPressed by interactionSource.collectIsPressedAsState()
            val corner by animateDpAsState(
                targetValue = if (isPressed) pressedCorner else restCorner,
                animationSpec = PressShape.cornerSpring(),
                label = "btnGroupCorner_$index"
            )
            val tint by animateColorAsState(
                targetValue = if (selected) {
                    colorScheme.primary.copy(alpha = 0.88f)
                } else {
                    colorScheme.primaryContainer.copy(alpha = GlassAppearance.TintAlpha)
                },
                label = "btnGroupTint_$index"
            )
            val contentColor by animateColorAsState(
                targetValue = if (selected) colorScheme.onPrimary else colorScheme.onPrimaryContainer,
                label = "btnGroupContent_$index"
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .graphicsLayer {
                        val s = PressShape.scale(press.value)
                        scaleX = s
                        scaleY = s
                    }
                    .materialGlassSurface(
                        id = "${groupId}_$index",
                        cornerRadius = corner,
                        tintColor = tint
                    )
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { onSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold
                    ),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
 * Exact Rahkeen/MaterialGlass Floating Toolbar + detached 56dp FAB:
 * - Bar: 64dp tall, primaryContainer @ 75% alpha, 8dp padding hugging its items.
 * - Gap: 8dp between bar and FAB.
 * - FAB: 56dp square with 16dp corner (morphs on press to 1.12x scale), primary accent tint.
 */
@Composable
fun MaterialGlassFloatingToolbarWithFab(
    items: List<FloatingNavItem>,
    selectedRoute: String,
    onSelect: (String) -> Unit,
    fabIcon: ImageVector,
    fabContentDescription: String,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val barInteraction = remember { MutableInteractionSource() }
    val barPress = remember { Animatable(0f) }
    PressSpring(barInteraction, barPress)

    val fabInteraction = remember { MutableInteractionSource() }
    val fabPress = remember { Animatable(0f) }
    PressSpring(fabInteraction, fabPress)

    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabCorner by animateDpAsState(
        targetValue = if (fabPressed) 28.dp else 16.dp,
        animationSpec = PressShape.cornerSpring(),
        label = "fabCorner"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        // 64dp Floating Liquid Glass Pill Bar
        Row(
            modifier = Modifier
                .height(64.dp)
                .graphicsLayer {
                    val s = PressShape.scale(barPress.value * 0.25f)
                    scaleX = s
                    scaleY = s
                }
                .materialGlassSurface(
                    id = "floating_toolbar_bar",
                    cornerRadius = 32.dp,
                    tintColor = colorScheme.primaryContainer.copy(alpha = GlassAppearance.TintAlpha)
                )
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items.forEach { item ->
                val selected = item.route == selectedRoute
                val bg by animateColorAsState(
                    targetValue = if (selected) colorScheme.primary else Color.Transparent,
                    label = "navBg_${item.route}"
                )
                val fg by animateColorAsState(
                    targetValue = if (selected) colorScheme.onPrimary else colorScheme.onPrimaryContainer,
                    label = "navFg_${item.route}"
                )
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(24.dp))
                        .background(bg, RoundedCornerShape(24.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelect(item.route) }
                        .padding(horizontal = if (selected) 12.dp else 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = fg,
                        modifier = Modifier.size(21.dp)
                    )
                    if (selected) {
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = fg,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // 56dp Detached Liquid Glass Action FAB (16dp corner)
        Box(
            modifier = Modifier
                .size(56.dp)
                .graphicsLayer {
                    val s = PressShape.scale(fabPress.value)
                    scaleX = s
                    scaleY = s
                }
                .materialGlassSurface(
                    id = "floating_toolbar_fab",
                    cornerRadius = fabCorner,
                    tintColor = colorScheme.primary.copy(alpha = 0.88f)
                )
                .clickable(
                    interactionSource = fabInteraction,
                    indication = null,
                    onClick = onFabClick
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = fabIcon,
                contentDescription = fabContentDescription,
                tint = colorScheme.onPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

/**
 * Springy MaterialGlass icon button using PressShape (1.12x scale + stepped corner morph, NO ripples).
 */
@Composable
fun GlassIconButton(
    id: String,
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    emphasized: Boolean = false
) {
    val colorScheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val press = remember { Animatable(0f) }
    PressSpring(interactionSource, press)
    val isPressed by interactionSource.collectIsPressedAsState()

    val corner by animateDpAsState(
        targetValue = if (isPressed) PressShape.corner(size) else size / 2,
        animationSpec = PressShape.cornerSpring(),
        label = "iconCorner_$id"
    )
    val tint = if (emphasized) {
        colorScheme.primary.copy(alpha = 0.88f)
    } else {
        colorScheme.primaryContainer.copy(alpha = GlassAppearance.TintAlpha)
    }
    val fg = if (emphasized) colorScheme.onPrimary else colorScheme.onPrimaryContainer

    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                val s = PressShape.scale(press.value)
                scaleX = s
                scaleY = s
            }
            .materialGlassSurface(
                id = id,
                cornerRadius = corner,
                tintColor = tint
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
            tint = fg,
            modifier = Modifier.size(size * 0.48f)
        )
    }
}
