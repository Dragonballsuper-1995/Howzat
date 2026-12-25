package com.howzat.cricket.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.howzat.cricket.ui.theme.LocalHowzatColors
import org.intellij.lang.annotations.Language

/**
 * Inspired by Rahkeen/MaterialGlass (m3e × LG):
 * AGSL RuntimeShader that computes a rounded-rect signed distance field (SDF),
 * beveled glass surface normals, subtle edge refraction highlight, and specular Fresnel lift.
 * Runs on Android 13+ (API 33+); automatically falls back cleanly on older versions.
 */
@Language("AGSL")
private const val LIQUID_GLASS_HIGHLIGHT_AGSL = """
uniform float2 uSize;
uniform float uRadius;
uniform float2 uLightPos;
uniform float4 uTintColor;
uniform float uHighlightStrength;
uniform float uIsDark;

float sdRoundRect(float2 p, float2 b, float r) {
    float2 q = abs(p) - b + float2(r);
    return length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - r;
}

half4 main(float2 fragCoord) {
    float2 center = uSize * 0.5;
    float2 p = fragCoord - center;
    float r = min(uRadius, min(center.x, center.y));
    float d = sdRoundRect(p, center, r);

    if (d > 1.0) {
        return half4(0.0);
    }

    // Approximate beveled edge normal from SDF gradient
    float eps = 1.5;
    float nx = sdRoundRect(p + float2(eps, 0.0), center, r) - sdRoundRect(p - float2(eps, 0.0), center, r);
    float ny = sdRoundRect(p + float2(0.0, eps), center, r) - sdRoundRect(p - float2(0.0, eps), center, r);
    float2 n = normalize(float2(nx, ny) + float2(0.0001));

    // Distance inward from edge for rim refraction sheen
    float edgeBand = 1.0 - smoothstep(0.0, 22.0, -d);
    float rim = 1.0 - smoothstep(0.0, 2.2, abs(d + 1.0));

    float2 toLight = normalize(uLightPos - fragCoord + float2(0.0001));
    float spec = pow(max(dot(n, -toLight), 0.0), 3.0);
    float specularLight = (spec * 0.55 + edgeBand * 0.25) * uHighlightStrength;

    // Subtle chromatic edge dispersion hint
    float3 chroma = float3(
        edgeBand * 0.04 * n.x,
        edgeBand * 0.02,
        edgeBand * -0.04 * n.x
    );

    float lightAlpha = (uIsDark > 0.5) ? 0.36 : 0.65;
    float3 col = uTintColor.rgb + float3(1.0) * (specularLight * lightAlpha) + chroma;
    float rimAlpha = rim * ((uIsDark > 0.5) ? 0.42 : 0.78);
    float outAlpha = clamp(uTintColor.a + specularLight * 0.16 + rimAlpha, 0.0, 1.0);
    return half4(col * outAlpha, outAlpha);
}
"""

@Stable
class GlassGroup(val mergeRadius: Dp = 20.dp) {
    internal val rects = mutableStateListOf<Rect>()
}

@Composable
fun rememberGlassGroup(mergeRadius: Dp = 20.dp): GlassGroup = remember(mergeRadius) {
    GlassGroup(mergeRadius)
}

/**
 * Tiered Liquid Glass modifier:
 * - API 33+: SDF AGSL specular refraction overlay + crisp multi-stop Fresnel border + shadow
 * - API 31-32: Hardware RenderEffect-friendly translucent frosted layer + specular border
 * - API 26-30: Crisp frosted translucent glass card fallback
 */
fun Modifier.liquidGlass(
    cornerRadius: Dp = 24.dp,
    tintColor: Color? = null,
    elevated: Boolean = false,
    accentGlow: Color? = null,
    lightOffset: Offset? = null,
    highlightStrength: Float = 0.85f,
    blurRadius: Dp = 18.dp,
    enableBackdropBlur: Boolean = false
): Modifier = composed {
    val extras = LocalHowzatColors.current
    val shape: Shape = RoundedCornerShape(cornerRadius)
    val baseTint = tintColor ?: if (elevated) extras.glassElevated else extras.glassSurface

    val borderBrush = Brush.linearGradient(
        colors = listOf(
            accentGlow?.copy(alpha = if (extras.isDark) 0.75f else 0.55f) ?: extras.glassBorderTop,
            if (extras.isDark) Color(0x18FFFFFF) else Color(0x88FFFFFF),
            accentGlow?.copy(alpha = 0.25f) ?: extras.glassBorderBottom
        )
    )

    val shadowColor = accentGlow?.copy(alpha = if (extras.isDark) 0.28f else 0.16f)
        ?: if (extras.isDark) Color(0x55000000) else Color(0x1F0B1220)

    this
        .shadow(
            elevation = if (elevated) 14.dp else 6.dp,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
        .clip(shape)
        .then(
            if (enableBackdropBlur && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Modifier.graphicsLayer {
                    val px = blurRadius.toPx().coerceAtLeast(1f)
                    renderEffect = RenderEffect.createBlurEffect(
                        px, px, Shader.TileMode.CLAMP
                    ).asComposeRenderEffect()
                }
            } else {
                Modifier
            }
        )
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    baseTint.copy(alpha = (baseTint.alpha + if (extras.isDark) 0.06f else 0.08f).coerceAtMost(0.95f)),
                    baseTint,
                    baseTint.copy(alpha = (baseTint.alpha - 0.04f).coerceAtLeast(0.08f))
                )
            ),
            shape = shape
        )
        .drawWithCache {
            val radiusPx = cornerRadius.toPx()
            val shader = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                runCatching { RuntimeShader(LIQUID_GLASS_HIGHLIGHT_AGSL) }.getOrNull()
            } else {
                null
            }
            onDrawBehind {
                if (shader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val lp = lightOffset ?: Offset(size.width * 0.18f, size.height * 0.06f)
                    shader.setFloatUniform("uSize", size.width.coerceAtLeast(1f), size.height.coerceAtLeast(1f))
                    shader.setFloatUniform("uRadius", radiusPx)
                    shader.setFloatUniform("uLightPos", lp.x, lp.y)
                    shader.setFloatUniform(
                        "uTintColor",
                        baseTint.red,
                        baseTint.green,
                        baseTint.blue,
                        if (extras.isDark) 0.06f else 0.12f
                    )
                    shader.setFloatUniform("uHighlightStrength", highlightStrength)
                    shader.setFloatUniform("uIsDark", if (extras.isDark) 1f else 0f)
                    drawRoundRect(
                        brush = androidx.compose.ui.graphics.ShaderBrush(shader),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                } else {
                    // Fallback top-edge specular sheen for API < 33
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = if (extras.isDark) 0.14f else 0.45f),
                                Color.Transparent
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width * 0.7f, size.height * 0.55f)
                        ),
                        cornerRadius = CornerRadius(radiusPx, radiusPx)
                    )
                }
            }
        }
        .border(
            border = BorderStroke(
                width = if (accentGlow != null) 1.25.dp else 1.dp,
                brush = borderBrush
            ),
            shape = shape
        )
}
