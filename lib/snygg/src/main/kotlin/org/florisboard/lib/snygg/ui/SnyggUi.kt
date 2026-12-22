/*
 * Copyright (C) 2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.florisboard.lib.snygg.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.DefaultShadowColor
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFontFamilyResolver
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.takeOrElse
import com.materialkolor.dynamicColorScheme
import kotlinx.coroutines.runBlocking
import org.florisboard.lib.color.MaterialYouFlags
import org.florisboard.lib.color.systemAccentOrDefault
import org.florisboard.lib.snygg.CompiledFontFamilyData
import org.florisboard.lib.snygg.Snygg
import org.florisboard.lib.snygg.SnyggQueryAttributes
import org.florisboard.lib.snygg.SnyggRule
import org.florisboard.lib.snygg.SnyggSelector
import org.florisboard.lib.snygg.SnyggSinglePropertySet
import org.florisboard.lib.snygg.SnyggSinglePropertySetEditor
import org.florisboard.lib.snygg.SnyggStylesheet
import org.florisboard.lib.snygg.SnyggTheme
import org.florisboard.lib.snygg.value.SnyggAssetResolver
import org.florisboard.lib.snygg.value.SnyggDefaultAssetResolver
import org.florisboard.lib.snygg.value.SnyggDpSizeValue
import org.florisboard.lib.snygg.value.SnyggNoValue
import org.florisboard.lib.snygg.value.SnyggPaddingValue
import org.florisboard.lib.snygg.value.SnyggStaticColorValue
import org.florisboard.lib.snygg.value.SnyggUriValue
import org.florisboard.lib.snygg.value.SnyggValue

internal val LocalSnyggTheme: ProvidableCompositionLocal<SnyggTheme> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggDynamicLightColorScheme: ProvidableCompositionLocal<ColorScheme> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggDynamicDarkColorScheme: ProvidableCompositionLocal<ColorScheme> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggFontSizeMultiplier: ProvidableCompositionLocal<Float> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggAssetResolver: ProvidableCompositionLocal<SnyggAssetResolver> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

/**
 * Optional override of the font of all [SnyggText] composables below it: a font family which replaces the one of the
 * stylesheet, and a size change (in sp) which is added to the font size of the stylesheet.
 */
class SnyggFontOverride(val fontFamily: FontFamily?, val fontSizeDelta: Float)

val LocalSnyggFontOverride: ProvidableCompositionLocal<SnyggFontOverride?> = compositionLocalOf { null }

internal val LocalSnyggPreloadedCustomFontFamilies: ProvidableCompositionLocal<CompiledFontFamilyData> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggParentStyle: ProvidableCompositionLocal<SnyggSinglePropertySet> =
    compositionLocalOf {
        error("ProvideSnyggTheme not called.")
    }

internal val LocalSnyggParentSelector: ProvidableCompositionLocal<SnyggSelector> =
    compositionLocalOf {
        SnyggSelector.NONE
    }

/**
 * Creates a [SnyggTheme] that is remembered across compositions.
 *
 * When the stylesheet changes the [SnyggTheme] is recompiled.
 *
 * @param stylesheet [SnyggStylesheet] the [SnyggTheme] is compiled from
 * @param assetResolver The [SnyggAssetResolver] used to resolve [an asset Uri][org.florisboard.lib.snygg.value.SnyggUriValue]
 *
 * @since 0.5.0-alpha01
 *
 * @see SnyggAssetResolver
 * @see SnyggDefaultAssetResolver
 */
@Composable
fun rememberSnyggTheme(
    stylesheet: SnyggStylesheet,
    assetResolver: SnyggAssetResolver = SnyggDefaultAssetResolver,
) = remember(stylesheet, assetResolver) {
    SnyggTheme.compileFrom(stylesheet, assetResolver)
}

/**
 * Provides the snygg theme to use for all snygg ui composable functions.
 * This function **must** be called for snygg ui composables to work.
 *
 * Use [rememberSnyggTheme] to convert a [SnyggStylesheet] to a [SnyggTheme].
 *
 * @param snyggTheme The [SnyggTheme] for the composable functions.
 * @param dynamicAccentColor The [Color] for the dynamic color schemes.
 * [Color.Unspecified] means default/material you color.
 * @param assetResolver The [SnyggAssetResolver] used to resolve [an asset Uri][org.florisboard.lib.snygg.value.SnyggUriValue].
 *
 * @since 0.5.0-alpha01
 *
 * @see rememberSnyggTheme
 * @see SnyggAssetResolver
 * @see SnyggDefaultAssetResolver
 */
@Composable
fun ProvideSnyggTheme(
    snyggTheme: SnyggTheme,
    dynamicAccentColor: Color = Color.Unspecified,
    fontSizeMultiplier: Float = 1.0f,
    assetResolver: SnyggAssetResolver = SnyggDefaultAssetResolver,
    rootAttributes: SnyggQueryAttributes = emptyMap(),
    materialYouFlags: MaterialYouFlags = MaterialYouFlags(),
    content: @Composable () -> Unit,
) {
    val (colorPalette, contrastLevel, specVersion) = materialYouFlags
    val lightScheme = dynamicColorScheme(
        primary = systemAccentOrDefault(dynamicAccentColor),
        isDark = false,
        style = colorPalette,
        contrastLevel = contrastLevel.value,
        specVersion = specVersion
    )
    val darkScheme = dynamicColorScheme(
        primary = systemAccentOrDefault(dynamicAccentColor),
        isDark = true,
        style = colorPalette,
        contrastLevel = contrastLevel.value,
        specVersion = specVersion
    )

    val resolver = LocalFontFamilyResolver.current
    val customFontFamilies = remember(snyggTheme) {
        runBlocking {
            snyggTheme.fontFamilies.mapValues { (_, fontFamily) ->
                runCatching { resolver.preload(fontFamily) }.fold(
                    onSuccess = { fontFamily },
                    onFailure = { FontFamily.Default },
                )
            }
        }
    }

    val initFontSize = MaterialTheme.typography.bodyMedium.fontSize
    val initParentStyle = remember(initFontSize) {
        SnyggSinglePropertySetEditor().run {
            fontSize = fontSize(initFontSize)
            build()
        }
    }

    CompositionLocalProvider(
        LocalSnyggTheme provides snyggTheme,
        LocalSnyggDynamicLightColorScheme provides lightScheme,
        LocalSnyggDynamicDarkColorScheme provides darkScheme,
        LocalSnyggFontSizeMultiplier provides fontSizeMultiplier,
        LocalSnyggAssetResolver provides assetResolver,
        LocalSnyggPreloadedCustomFontFamilies provides customFontFamilies,
        LocalSnyggParentStyle provides initParentStyle,
    ) {
        ProvideSnyggStyle("root", rootAttributes, SnyggSelector.NONE) {
            content()
        }
    }
}

/**
 * Multiplies the font size of all Snygg elements inside [content] by [scale].
 */
@Composable
fun ProvideSnyggFontScale(scale: Float, content: @Composable () -> Unit) {
    val current = LocalSnyggFontSizeMultiplier.current
    CompositionLocalProvider(LocalSnyggFontSizeMultiplier provides current * scale, content = content)
}

/**
 * Optional per-element color override. When provided, every Snygg element whose name equals [elementName] will use
 * the given [background] and/or [foreground] colors instead of the theme colors. Child elements without an own element
 * name inherit the overridden style.
 */
data class SnyggColorOverride(
    val elementName: String,
    val background: Color? = null,
    val foreground: Color? = null,
)

val LocalSnyggColorOverride: ProvidableCompositionLocal<SnyggColorOverride?> =
    compositionLocalOf { null }

/**
 * Optional global style transform. Applied to every queried style (also of custom elements using
 * [rememberSnyggThemeQuery]), so an app can recolor all elements at once.
 */
fun interface SnyggStyleTransform {
    fun transform(
        elementName: String,
        attributes: SnyggQueryAttributes,
        selector: SnyggSelector?,
        style: SnyggSinglePropertySet,
    ): SnyggSinglePropertySet
}

/** Returns a copy of this style with the given colors replaced. */
fun SnyggSinglePropertySet.withColors(
    background: Color? = null,
    foreground: Color? = null,
): SnyggSinglePropertySet {
    val map = properties.toMutableMap()
    background?.let { map[Snygg.Background] = SnyggStaticColorValue(it) }
    foreground?.let { map[Snygg.Foreground] = SnyggStaticColorValue(it) }
    return SnyggSinglePropertySet(map)
}

val LocalSnyggStyleTransform: ProvidableCompositionLocal<SnyggStyleTransform?> =
    compositionLocalOf { null }

@Composable
internal fun ProvideSnyggStyle(
    elementName: String?,
    attributes: SnyggQueryAttributes,
    selector: SnyggSelector?,
    content: @Composable (style: SnyggSinglePropertySet) -> Unit
) {
    val theme = LocalSnyggTheme.current
    val queriedStyle = theme.rememberQuery(elementName, attributes, selector)
    val colorOverride = LocalSnyggColorOverride.current
    val style = if (colorOverride != null && elementName != null && colorOverride.elementName == elementName) {
        val overridden = queriedStyle.properties.toMutableMap()
        colorOverride.background?.let { overridden[Snygg.Background] = SnyggStaticColorValue(it) }
        colorOverride.foreground?.let { overridden[Snygg.Foreground] = SnyggStaticColorValue(it) }
        SnyggSinglePropertySet(overridden)
    } else {
        queriedStyle
    }
    val parentSelector = selector ?: LocalSnyggParentSelector.current
    CompositionLocalProvider(
        LocalSnyggParentStyle provides style,
        LocalSnyggParentSelector provides parentSelector,
        LocalContentColor provides style.foreground(),
    ) {
        content(style)
    }
}

val SnyggRule.Companion.Saver: Saver<SnyggRule?, String>
    get() = Saver(
        save = { it?.toString() ?: "" },
        restore = { fromOrNull(it) },
    )

val SnyggRule.Companion.NonNullSaver: Saver<SnyggRule, String>
    get() = Saver(
        save = { it.toString() },
        restore = { fromOrNull(it)!! },
    )

/**
 * Remembers the [PropertySet][SnyggSinglePropertySet] for the params given.
 *
 * @param elementName The name of this element. If `null` the style will be inherited from the parent element.
 * @param attributes The attributes of the element used to refine the query.
 * @param selector A specific SnyggSelector to query the style for.
 *
 * @return the [queried property set][SnyggSinglePropertySet] for usage in custom elements
 */
@Composable
fun rememberSnyggThemeQuery(
    elementName: String,
    attributes: SnyggQueryAttributes = emptyMap(),
    selector: SnyggSelector? = null,
): SnyggSinglePropertySet {
    val theme = LocalSnyggTheme.current
    return theme.rememberQuery(elementName, attributes, selector)
}

@Composable
internal fun SnyggTheme.rememberQuery(
    elementName: String?,
    attributes: SnyggQueryAttributes,
    selector: SnyggSelector? = null,
): SnyggSinglePropertySet {
    val mergedSelector = selector ?: LocalSnyggParentSelector.current
    val parentStyle = LocalSnyggParentStyle.current
    val dynamicLightColorScheme = LocalSnyggDynamicLightColorScheme.current
    val dynamicDarkColorScheme = LocalSnyggDynamicDarkColorScheme.current
    val fontSizeMultiplier = LocalSnyggFontSizeMultiplier.current
    val styleTransform = LocalSnyggStyleTransform.current
    return remember(this, elementName, attributes, mergedSelector, parentStyle, dynamicLightColorScheme, dynamicDarkColorScheme, fontSizeMultiplier, styleTransform) {
        val queried = query(
            elementName = elementName ?: "",
            attributes,
            mergedSelector,
            parentStyle,
            dynamicLightColorScheme,
            dynamicDarkColorScheme,
            fontSizeMultiplier,
        )
        if (styleTransform != null && elementName != null) {
            styleTransform.transform(elementName, attributes, selector ?: mergedSelector, queried)
        } else {
            queried
        }
    }
}

/// Modifier helpers

internal fun Modifier.snyggBackground(
    style: SnyggSinglePropertySet,
    default: Color = Color.Unspecified,
    shape: Shape = style.shape(),
    allowClip: Boolean = true,
): Modifier {
    val modifier = when (val bg = style.background) {
        is SnyggStaticColorValue -> this.background(
            color = bg.color,
            shape = shape,
        )
        else if (default.isSpecified) -> {
            this.background(
                color = default,
                shape = shape,
            )
        }
        else -> this
    }
    if (allowClip && style.clip !is SnyggNoValue) {
        return modifier.clip(shape)
    }
    return modifier
}

/**
 * Draws light reflections over the element (after its content), cut to [shape]: a glow in the upper left corner that
 * fades out toward the top and left edges (25% deep), a softer glow in the lower right corner and a glossy rim.
 * [strength] is 0..1 (0 = nothing, 0.3 = standard look). [color] is the color of the rim and the glow; unspecified =
 * black on a light face and white on a dark face.
 */
internal fun Modifier.snyggShine(
    style: SnyggSinglePropertySet,
    shape: Shape,
    strength: Float,
    color: Color = Color.Unspecified,
    rim: Float = 1f,
    multi: Boolean = false,
    compact: Boolean = false,
): Modifier {
    if (strength <= 0f) return this
    val bg = style.background.colorOrDefault(default = Color.Unspecified)
    val light = if (bg.isSpecified && bg.alpha > 0.3f) {
        bg.luminance() > 0.52f
    } else {
        // A key without a face (borderless): the letters tell what is behind them
        val fg = style.foreground.colorOrDefault(default = Color.Unspecified)
        fg.isSpecified && fg.luminance() < 0.5f
    }
    val base = if (color.isSpecified) color.copy(alpha = 1f) else if (light) Color.Black else Color.White
    // A black effect is drawn softer (like on a light face), every other color like white on a dark face
    val soft = base.luminance() < 0.1f
    val factor = strength / 0.3f
    fun a(value: Float) = (value * factor).coerceIn(0f, 1f)
    // The rim has its own strength (Settings > "Edge light"), 1 = the standard rim; the general strength does not change it
    fun r(value: Float) = (value * rim).coerceIn(0f, 1f)
    val rimStart = base.copy(alpha = r(if (soft) 0.55f else 0.85f))
    val rimMid = base.copy(alpha = r(if (soft) 0.06f else 0.12f))
    val rimEnd = base.copy(alpha = r(if (soft) 0.20f else 0.35f))
    // Multicolor: a rainbow around the rim and a band of colors for the glow
    // (only built for the multicolor choice, so ordinary keys do not allocate these lists)
    val rainbow = if (multi) {
        listOf(0xFFFF4FA3, 0xFFFF9A3C, 0xFFFFE23C, 0xFF5CE65C, 0xFF3CC8FF, 0xFF8A5CFF).map { Color(it) }
    } else {
        emptyList()
    }
    val rimRainbow = if (multi) (rainbow + rainbow.first()).map { it.copy(alpha = r(1f)) } else emptyList()
    // The glow of the space key (compact) is 30% weaker
    val glowScale = if (compact) 0.7f else 1f
    // The upper left glow of the space key is another 30% weaker (the lower right corner glow keeps [glowScale])
    val upperGlowScale = if (compact) glowScale * 0.7f else 1f
    val glowBand = if (multi) {
        listOf(0.34f, 0.30f, 0.26f, 0.22f, 0.16f).mapIndexed { i, v -> rainbow[i].copy(alpha = a(v * upperGlowScale)) }
    } else {
        emptyList()
    }
    // The diagonal glow: strongest in the upper left corner, gone at 40% of the diagonal
    val glowStart = base.copy(alpha = a((if (soft) 0.216f else 0.34f) * upperGlowScale))
    val glowMid = base.copy(alpha = a((if (soft) 0.115f else 0.18f) * upperGlowScale))
    // A second, softer glow in the lower right corner
    // (a light gray shadow on a light face when the color is automatic, the chosen color otherwise, never black)
    // On a light face with the automatic color a white glow would be invisible, so a light gray shadow is drawn instead
    val grayCorner = soft && !color.isSpecified && light
    val cornerColor = if (!soft) base else if (grayCorner) Color.Black else null
    val cornerGlow = (cornerColor ?: Color.Transparent).copy(alpha = a((if (grayCorner) 0.12f else 0.168f) * glowScale))
    val showCornerGlow = cornerColor != null && !multi
    return this.drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val path = androidx.compose.ui.graphics.Path()
        when (outline) {
            is androidx.compose.ui.graphics.Outline.Rectangle -> path.addRect(outline.rect)
            is androidx.compose.ui.graphics.Outline.Rounded -> path.addRoundRect(outline.roundRect)
            is androidx.compose.ui.graphics.Outline.Generic -> path.addPath(outline.path)
        }
        val w = size.width.coerceAtLeast(1f)
        val h = size.height.coerceAtLeast(1f)
        val rimWidth = 1.6.dp.toPx()
        val rimBrush = if (multi) {
            androidx.compose.ui.graphics.Brush.sweepGradient(
                colors = rimRainbow,
                center = androidx.compose.ui.geometry.Offset(w / 2f, h / 2f),
            )
        } else {
            androidx.compose.ui.graphics.Brush.linearGradient(
                0f to rimStart,
                0.5f to rimMid,
                1f to rimEnd,
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = androidx.compose.ui.geometry.Offset(w, h),
            )
        }
        // The glow fades out toward the top and left edges (25% deep): no shadow, the glow itself disappears
        val fadeTop = androidx.compose.ui.graphics.Brush.verticalGradient(
            0f to Color.Transparent,
            0.25f to Color.Black,
            startY = 0f,
            endY = h,
        )
        // A compact key (the wide, low space key) sizes the glow by its height instead of its width
        val glowSide = h * 2.4f
        val fadeLeft = androidx.compose.ui.graphics.Brush.horizontalGradient(
            0f to Color.Transparent,
            0.25f to Color.Black,
            startX = 0f,
            endX = if (compact) h else w,
        )
        val glowEnd = if (compact) {
            androidx.compose.ui.geometry.Offset(glowSide, glowSide * 0.55f)
        } else {
            androidx.compose.ui.geometry.Offset(w, h)
        }
        val layerPaint = androidx.compose.ui.graphics.Paint()
        val layerBounds = androidx.compose.ui.geometry.Rect(0f, 0f, w, h)
        val glowBrush = if (multi) {
            androidx.compose.ui.graphics.Brush.linearGradient(
                0f to glowBand[0],
                0.09f to glowBand[1],
                0.18f to glowBand[2],
                0.27f to glowBand[3],
                0.36f to glowBand[4],
                0.46f to glowBand[4].copy(alpha = 0f),
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = glowEnd,
            )
        } else {
            androidx.compose.ui.graphics.Brush.linearGradient(
                0f to glowStart,
                (if (compact) 0.25f else 0.17f) to glowMid,
                (if (compact) 0.7f else 0.4f) to glowStart.copy(alpha = 0f),
                start = androidx.compose.ui.geometry.Offset.Zero,
                end = glowEnd,
            )
        }
        // The space key glow: a right triangle in the upper left corner whose hypotenuse is a curve bent toward the
        // corner; the edge is feathered by drawing the shape several times at slightly different sizes
        val useTriangle = compact && !multi
        val triangle = androidx.compose.ui.graphics.Path().apply {
            moveTo(0f, 0f)
            lineTo(h * 1.2f, 0f)
            quadraticBezierTo(h * 0.26f, h * 0.14f, 0f, h * 0.7f)
            close()
        }
        val triangleBrush = androidx.compose.ui.graphics.Brush.radialGradient(
            0f to glowStart,
            0.5f to glowMid,
            1f to glowStart.copy(alpha = 0f),
            center = androidx.compose.ui.geometry.Offset.Zero,
            radius = (h * 1.5f).coerceAtLeast(1f),
        )
        val cornerBrush = androidx.compose.ui.graphics.Brush.radialGradient(
            colors = listOf(cornerGlow, Color.Transparent),
            center = androidx.compose.ui.geometry.Offset(w, h),
            radius = (if (compact) h * 1.4f else maxOf(w, h) * 0.5f).coerceAtLeast(1f),
        )
        onDrawWithContent {
            drawContent()
            clipPath(path) {
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(layerBounds, layerPaint)
                    if (useTriangle) {
                        for (i in 0 until 12) {
                            val sc = 0.51f + 0.0764f * i
                            scale(sc, sc, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                                drawPath(path = triangle, brush = triangleBrush, alpha = 0.22f)
                            }
                        }
                    } else {
                        drawRect(brush = glowBrush)
                    }
                    drawRect(brush = fadeTop, blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                    drawRect(brush = fadeLeft, blendMode = androidx.compose.ui.graphics.BlendMode.DstIn)
                    canvas.restore()
                }
                if (showCornerGlow) drawRect(brush = cornerBrush)
                // The rim is drawn twice as wide and cut to the shape, so only the inner half shows
                drawPath(
                    path = path,
                    brush = rimBrush,
                    style = Stroke(width = rimWidth * 2f),
                )
            }
        }
    }
}

internal fun Modifier.snyggBorder(
    style: SnyggSinglePropertySet,
    width: Dp = style.borderWidth.dpSize().takeOrElse { 0.dp }.coerceAtLeast(0.dp),
    color: Color = style.borderColor.colorOrDefault(default = Color.Unspecified),
    shape: Shape = style.shape(),
): Modifier {
    return if (color.isSpecified) {
        this.border(width, color, shape)
    } else {
        this
    }
}

internal fun Modifier.snyggMargin(
    style: SnyggSinglePropertySet,
): Modifier {
    return when (style.margin) {
        is SnyggPaddingValue -> this.padding(style.margin.values)
        else -> return this
    }
}

internal fun Modifier.snyggPadding(
    style: SnyggSinglePropertySet,
    default: PaddingValues? = null,
): Modifier {
    return when (style.padding) {
        is SnyggPaddingValue -> this.padding(style.padding.values)
        else if (default != null) -> this.padding(default)
        else -> return this
    }
}

internal fun Modifier.snyggShadow(
    style: SnyggSinglePropertySet,
    elevation: Dp = style.shadowElevation.dpSize().takeOrElse { 0.dp }.coerceAtLeast(0.dp),
    shape: Shape = style.shape(),
    color: Color = style.shadowColor.colorOrDefault(default = DefaultShadowColor),
): Modifier {
    return this.shadow(elevation, shape, clip = false, ambientColor = color, spotColor = color)
}

@Composable
internal fun Modifier.snyggIconSize(
    style: SnyggSinglePropertySet,
): Modifier {
    return with(LocalDensity.current) {
        val fontSize = style.fontSize(default = 0.sp)
        if (fontSize.isSp && fontSize >= 1.sp) {
            this@snyggIconSize.size(fontSize.toDp())
        } else {
            this@snyggIconSize
        }
    }
}

/// SnyggValue helpers

internal fun SnyggValue.colorOrDefault(default: Color): Color {
    return when (this) {
        is SnyggStaticColorValue -> this.color
        else -> default
    }
}

internal fun SnyggValue.dpSize(default: Dp = Dp.Unspecified): Dp {
    return when (this) {
        is SnyggDpSizeValue -> this.dp
        else -> default
    }
}

fun SnyggValue.uriOrNull(): String? {
    return when (this) {
        is SnyggUriValue -> this.uri
        else -> null
    }
}
