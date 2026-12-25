package com.howzat.cricket.ui.glass

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.intellij.lang.annotations.Language

internal const val MAX_GLASS_SHAPES = 12

/**
 * Authentic AGSL Liquid Glass shader ported from Rahkeen/MaterialGlass:
 * - Multi-shape SDF smoothUnion with tracked per-shape tint blending (`sceneSDFTint`)
 * - Circular extruded bevel profile: extrusion * sqrt(1 - (1 - t)^2)
 * - True Snell's Law crown glass refraction (eta = 1.0 / 1.5)
 * - Chromatic aberration across R / G / B backdrop samples
 * - Angled 45° mirrored Fresnel rim lighting
 */
@Language("AGSL")
private const val MATERIAL_GLASS_AGSL = """
    uniform shader background;
    uniform float2 centers[$MAX_GLASS_SHAPES];
    uniform float2 halfSizes[$MAX_GLASS_SHAPES];
    uniform float4 cornerRadii[$MAX_GLASS_SHAPES];
    uniform float4 tints[$MAX_GLASS_SHAPES];
    uniform float mergeRadii[$MAX_GLASS_SHAPES];
    uniform int count;

    uniform float extrusion;
    uniform float bevelWidth;
    uniform float strength;
    uniform float aberration;
    uniform float lightAngle;
    uniform float fresnelPower;
    uniform float rimSharpness;
    uniform float rimStrength;
    uniform float rimFloor;

    const float eps = 1.0;

    float sdRoundedRect(float2 p, float2 halfSize, float4 radii) {
        float2 side = p.x > 0.0 ? radii.yz : radii.xw;
        float cornerRadius = p.y > 0.0 ? side.y : side.x;
        cornerRadius = clamp(cornerRadius, 0.0, min(halfSize.x, halfSize.y));
        float2 q = abs(p) - halfSize + cornerRadius;
        return -(length(max(q, 0.0)) + min(max(q.x, q.y), 0.0) - cornerRadius);
    }

    float smoothUnion(float a, float b, float k) {
        if (k <= 0.0) {
            return max(a, b);
        }
        float h = clamp(0.5 + 0.5 * (a - b) / k, 0.0, 1.0);
        return mix(b, a, h) + k * h * (1.0 - h);
    }

    float sceneSDF(float2 point) {
        float d = -1.0e5;
        float nearest = -1.0e5;
        float nearestMerge = 0.0;
        for (int i = 0; i < $MAX_GLASS_SHAPES; i++) {
            if (i >= count) break;
            float di = sdRoundedRect(point - centers[i], halfSizes[i], cornerRadii[i]);
            float merge = mergeRadii[i];
            d = smoothUnion(d, di, max(merge, nearestMerge));
            if (di > nearest) {
                nearest = di;
                nearestMerge = merge;
            }
        }
        return d;
    }

    float sceneSDFTint(float2 point, out float4 tint) {
        float d = -1.0e5;
        float nearest = -1.0e5;
        float nearestMerge = 0.0;
        tint = float4(0.0);
        for (int i = 0; i < $MAX_GLASS_SHAPES; i++) {
            if (i >= count) break;
            float di = sdRoundedRect(point - centers[i], halfSizes[i], cornerRadii[i]);
            float merge = mergeRadii[i];
            float k = max(merge, nearestMerge);
            float h = k <= 0.0
                ? (d > di ? 1.0 : 0.0)
                : clamp(0.5 + 0.5 * (d - di) / k, 0.0, 1.0);
            tint = mix(tints[i], tint, h);
            d = smoothUnion(d, di, k);
            if (di > nearest) {
                nearest = di;
                nearestMerge = merge;
            }
        }
        return d;
    }

    float sceneHeight(float2 point) {
        float d = sceneSDF(point);
        float t = clamp(d / bevelWidth, 0.0, 1.0);
        return extrusion * sqrt(1.0 - (1.0 - t) * (1.0 - t));
    }

    float3 sceneNormal(float2 point) {
        float hL = sceneHeight(point - float2(eps, 0.0));
        float hR = sceneHeight(point + float2(eps, 0.0));
        float hD = sceneHeight(point - float2(0.0, eps));
        float hU = sceneHeight(point + float2(0.0, eps));
        return normalize(float3(hL - hR, hD - hU, 2.0 * eps));
    }

    half4 main(float2 point) {
        float4 tint;
        float d = sceneSDFTint(point, tint);
        float aa = 1.0;
        float mask = smoothstep(-aa, aa, d);
        if (mask <= 0.0) {
            return half4(0.0);
        }

        if (d > bevelWidth + eps) {
            half3 seen = background.eval(point).rgb;
            return half4(mix(seen, half3(tint.rgb), tint.a), 1.0);
        }

        float3 n = sceneNormal(point);
        float3 viewDir = float3(0.0, 0.0, 1.0);
        float eta = 1.0 / 1.5;
        float3 refracted = refract(viewDir, n, eta);

        float2 offset = refracted.xy * strength;
        float2 abOffset = refracted.xy * aberration;
        half r = background.eval(point + offset + abOffset).r;
        half g = background.eval(point + offset).g;
        half b = background.eval(point + offset - abOffset).b;
        half3 refractedColor = half3(r, g, b);

        half3 tintedColor = mix(refractedColor, half3(tint.rgb), tint.a);

        float fresnel = pow(1.0 - dot(n, viewDir), fresnelPower);
        float2 lightDir = float2(cos(lightAngle), sin(lightAngle));
        float2 rimDir = normalize(n.xy + float2(1e-5, 0.0));
        float axis = dot(rimDir, lightDir);
        float directional = pow(abs(axis), rimSharpness);
        float rim = fresnel * (rimFloor + (1.0 - rimFloor) * directional) * rimStrength;
        half3 lit = clamp(tintedColor + half3(rim), 0.0, 1.0);

        return mix(half4(0.0), half4(lit, 1.0), mask);
    }
"""

@Stable
data class GlassShapeEntry(
    val id: String,
    val center: Offset,
    val halfSize: Size,
    val cornerRadius: Float,
    val tint: Color,
    val mergeRadius: Float,
    val appearance: GlassAppearance
)

@Stable
class GlassScopeState(val appearance: GlassAppearance = GlassAppearance()) {
    internal var scopeOrigin: Offset = Offset.Zero
    internal val shapes = mutableStateMapOf<String, GlassShapeEntry>()

    fun updateShape(entry: GlassShapeEntry) {
        shapes[entry.id] = entry
    }

    fun removeShape(id: String) {
        shapes.remove(id)
    }
}

val LocalGlassScope = staticCompositionLocalOf<GlassScopeState?> { null }

/**
 * Three-layer MaterialGlass pipeline:
 * 1. `backdrop` — captured once into a `GraphicsLayer` (scrolling content, dot grid, cards).
 * 2. Single-pass AGSL refracted glass surface rendered from all registered floating pieces (API 33+).
 * 3. `floatingOverlay` — razor-sharp icons, labels, and interactive controls positioned directly over the glass.
 */
@Composable
fun GlassScope(
    modifier: Modifier = Modifier,
    appearance: GlassAppearance = GlassAppearance(),
    backdrop: @Composable BoxScope.() -> Unit,
    floatingOverlay: @Composable BoxScope.() -> Unit
) {
    val state = remember(appearance) { GlassScopeState(appearance) }
    val density = LocalDensity.current
    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            runCatching { RuntimeShader(MATERIAL_GLASS_AGSL) }.getOrNull()
        } else null
    }
    val backdropLayer: GraphicsLayer = rememberGraphicsLayer()

    CompositionLocalProvider(LocalGlassScope provides state) {
        Box(
            modifier = modifier
                .onGloballyPositioned { coords ->
                    state.scopeOrigin = coords.positionInRoot()
                }
        ) {
            // Layer 1: Scrolling / live backdrop captured into GraphicsLayer
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawWithContent {
                        backdropLayer.record {
                            this@drawWithContent.drawContent()
                        }
                        drawLayer(backdropLayer)
                    },
                content = backdrop
            )

            // Layer 2: Single-pass AGSL refracted glass overlay (API 33+)
            if (shader != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val activeShapes = state.shapes.values.take(MAX_GLASS_SHAPES)
                if (activeShapes.isNotEmpty()) {
                    val primaryAppearance = activeShapes.first().appearance
                    val blurPx = with(density) { primaryAppearance.blurRadius.toPx() }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                configureShader(shader, activeShapes, density, primaryAppearance)
                                val refraction = RenderEffect.createRuntimeShaderEffect(shader, "background")
                                val effect = if (blurPx > 0f) {
                                    RenderEffect.createChainEffect(
                                        refraction,
                                        RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                                    )
                                } else refraction
                                renderEffect = effect.asComposeRenderEffect()
                            }
                            .drawWithContent {
                                drawLayer(backdropLayer)
                            }
                    )
                }
            }

            // Layer 3: Crisp floating glass controls (text, icons, touch handlers)
            Box(
                modifier = Modifier.fillMaxSize(),
                content = floatingOverlay
            )
        }
    }
}

private fun configureShader(
    shader: RuntimeShader,
    shapes: List<GlassShapeEntry>,
    density: Density,
    appearance: GlassAppearance
) = with(density) {
    val centers = FloatArray(MAX_GLASS_SHAPES * 2)
    val halfSizes = FloatArray(MAX_GLASS_SHAPES * 2)
    val radii = FloatArray(MAX_GLASS_SHAPES * 4)
    val tints = FloatArray(MAX_GLASS_SHAPES * 4)
    val merges = FloatArray(MAX_GLASS_SHAPES)

    shapes.forEachIndexed { i, s ->
        centers[i * 2] = s.center.x
        centers[i * 2 + 1] = s.center.y
        halfSizes[i * 2] = s.halfSize.width
        halfSizes[i * 2 + 1] = s.halfSize.height
        radii[i * 4] = s.cornerRadius
        radii[i * 4 + 1] = s.cornerRadius
        radii[i * 4 + 2] = s.cornerRadius
        radii[i * 4 + 3] = s.cornerRadius
        tints[i * 4] = s.tint.red
        tints[i * 4 + 1] = s.tint.green
        tints[i * 4 + 2] = s.tint.blue
        tints[i * 4 + 3] = s.tint.alpha
        merges[i] = s.mergeRadius
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        shader.setIntUniform("count", shapes.size)
        shader.setFloatUniform("centers", centers)
        shader.setFloatUniform("halfSizes", halfSizes)
        shader.setFloatUniform("cornerRadii", radii)
        shader.setFloatUniform("tints", tints)
        shader.setFloatUniform("mergeRadii", merges)
        shader.setFloatUniform("extrusion", appearance.extrusion.toPx())
        shader.setFloatUniform("bevelWidth", appearance.bevelWidth.toPx())
        shader.setFloatUniform("strength", appearance.strength)
        shader.setFloatUniform("aberration", appearance.aberration)
        shader.setFloatUniform("lightAngle", Math.toRadians(45.0).toFloat())
        shader.setFloatUniform("fresnelPower", 1f)
        shader.setFloatUniform("rimSharpness", 4f)
        shader.setFloatUniform("rimStrength", 1f)
        shader.setFloatUniform("rimFloor", 0.15f)
    }
}

/**
 * Registers a floating piece into the enclosing [GlassScope] for real backdrop refraction
 * on Android 13+, or draws crisp MaterialGlass fallback optics on API 26-32.
 */
fun Modifier.materialGlassSurface(
    id: String,
    cornerRadius: Dp,
    tintColor: Color,
    mergeRadius: Dp = 0.dp,
    appearance: GlassAppearance = GlassAppearance()
): Modifier = composed {
    val scope = LocalGlassScope.current
    val density = LocalDensity.current
    val shape = RoundedCornerShape(cornerRadius)
    val useFallback = scope == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU

    DisposableEffect(id, scope) {
        onDispose { scope?.removeShape(id) }
    }

    if (useFallback) {
        this
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tintColor.copy(alpha = (tintColor.alpha + 0.08f).coerceAtMost(0.95f)),
                        tintColor
                    )
                ),
                shape = shape
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.55f),
                        Color.White.copy(alpha = 0.12f),
                        Color.White.copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            )
    } else {
        this.onGloballyPositioned { coords ->
            val pos = coords.positionInRoot() - scope!!.scopeOrigin
            val w = coords.size.width.toFloat()
            val h = coords.size.height.toFloat()
            val rPx = with(density) { cornerRadius.toPx() }
            val mPx = with(density) { mergeRadius.toPx() }
            val heightDp = with(density) { h.toDp() }
            scope.updateShape(
                GlassShapeEntry(
                    id = id,
                    center = Offset(pos.x + w / 2f, pos.y + h / 2f),
                    halfSize = Size(w / 2f, h / 2f),
                    cornerRadius = rPx,
                    tint = tintColor,
                    mergeRadius = mPx,
                    appearance = appearance.sizedFor(heightDp)
                )
            )
        }
    }
}
