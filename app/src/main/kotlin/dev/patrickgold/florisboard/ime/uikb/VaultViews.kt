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

package dev.patrickgold.florisboard.ime.uikb

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import kotlinx.coroutines.delay
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.graphics.FilterQuality
import kotlin.math.max
import kotlin.math.roundToInt
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.drawGlyph
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import org.florisboard.lib.snygg.ui.LocalSnyggStyleTransform
import org.florisboard.lib.snygg.ui.SnyggStyleTransform
import org.florisboard.lib.snygg.ui.withColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One tappable value of a card or login. [value] is what is typed into the field, [shown] what is displayed. */
class VaultFieldView(
    val caption: String,
    val shown: String,
    val value: String,
    /** True for the card number: tapping it can start the automatic filling of the next fields. */
    val isCardNumber: Boolean = false,
)

/** A card or a login in a form both the keyboard panel and the settings screen can draw. */
class VaultEntryView(
    val id: String,
    val title: String,
    val hasImage: Boolean,
    val fields: List<VaultFieldView>,
    /** "VISA", "Mastercard" or "AMEX" for cards whose number is recognised, otherwise null. */
    val brand: String? = null,
    /** True for a login / passkey (its faint symbol is the person card), false for a bank card. */
    val isLogin: Boolean = false,
)

/** Recognises the card network from the first digits of the number. */
fun vaultCardBrand(number: String): String? {
    val d = number.filter { it.isDigit() }
    if (d.isEmpty()) return null
    if (d[0] == '4') return "VISA"
    if (d.length >= 2) {
        val two = d.substring(0, 2).toInt()
        if (two == 34 || two == 37) return "AMEX"
        if (two in 51..55) return "Mastercard"
    }
    if (d.length >= 4) {
        val four = d.substring(0, 4).toInt()
        if (four in 2221..2720) return "Mastercard"
    }
    return null
}

@Composable
fun vaultCardViews(cards: List<VaultCard>): List<VaultEntryView> {
    val capHolder = uiString(R.string.ui__vault__holder)
    val capNumber = uiString(R.string.ui__vault__number)
    val capExpiry = uiString(R.string.ui__vault__expiry)
    return cards.map { c ->
        VaultEntryView(
            id = c.id,
            title = c.title.ifBlank { UiVault.maskedNumber(c.number) },
            hasImage = c.hasImage,
            fields = listOf(
                VaultFieldView(capHolder, c.holder, c.holder),
                VaultFieldView(capNumber, UiVault.maskedNumber(c.number), c.number, isCardNumber = true),
                VaultFieldView(capExpiry, c.expiry, c.expiry),
            ).filter { it.value.isNotBlank() },
            brand = vaultCardBrand(c.number),
        )
    }
}

@Composable
fun vaultLoginViews(logins: List<VaultLogin>): List<VaultEntryView> {
    val capUser = uiString(R.string.ui__vault__username)
    val capPass = uiString(R.string.ui__vault__password)
    return logins.map { l ->
        VaultEntryView(
            id = l.id,
            title = l.site,
            hasImage = l.hasImage,
            isLogin = true,
            fields = listOf(
                VaultFieldView(capUser, l.username, l.username),
                VaultFieldView(capPass, "••••••••", l.password),
            ).filter { it.value.isNotBlank() },
        )
    }
}

@Composable
private fun rememberVaultImage(id: String, has: Boolean): ImageBitmap? {
    val context = LocalContext.current
    val version = UiVault.imageVersion
    val bmp by produceState<ImageBitmap?>(null, id, has, version) {
        value = if (!has) null else withContext(Dispatchers.IO) { UiVault.loadImage(context, id)?.asImageBitmap() }
    }
    return bmp
}

/** A blurred copy of the entry's picture (like the keys on a keyboard with a picture background). */
@Composable
private fun rememberVaultBlurred(id: String, has: Boolean): ImageBitmap? {
    val context = LocalContext.current
    val version = UiVault.imageVersion
    val bmp by produceState<ImageBitmap?>(null, id, has, version) {
        value = if (!has) null else withContext(Dispatchers.IO) {
            runCatching {
                val full = UiVault.loadImage(context, id) ?: return@runCatching null
                val scale = 240f / max(full.width, full.height)
                val w = max(1, (full.width * scale).roundToInt())
                val h = max(1, (full.height * scale).roundToInt())
                val small = android.graphics.Bitmap.createScaledBitmap(full, w, h, true)
                val pixels = IntArray(w * h)
                small.getPixels(pixels, 0, w, 0, 0, w, h)
                repeat(3) { gaussianPass(pixels, w, h, 8) }
                small.setPixels(pixels, 0, w, 0, 0, w, h)
                small.asImageBitmap()
            }.getOrNull()
        }
    }
    return bmp
}

/** On the keyboard the texts take their colour from the theme: when drawn on the dark frosted cells they are made white. */
@Composable
private fun WhiteTextOnFrosted(white: Boolean, content: @Composable () -> Unit) {
    if (!white) {
        content()
        return
    }
    val parent = LocalSnyggStyleTransform.current
    val transform = remember(parent) {
        SnyggStyleTransform { elementName, attributes, selector, style ->
            val base = parent?.transform(elementName, attributes, selector, style) ?: style
            if (elementName == FlorisImeUi.SmartbarCandidateWordText.elementName) {
                base.withColors(foreground = Color.White)
            } else {
                base
            }
        }
    }
    CompositionLocalProvider(LocalSnyggStyleTransform provides transform, content = content)
}

/**
 * Background of a data cell or of the title pill: plain grey, or (when the entry has a picture) the blurred picture
 * aligned with the sharp one and darkened a little, like the keys on a keyboard with a picture background.
 */
@Composable
private fun Modifier.vaultCellBackground(blurred: ImageBitmap?, cardPos: Offset, cardSize: Size): Modifier {
    var cellPos by remember { mutableStateOf(Offset.Zero) }
    val positioned = this.onGloballyPositioned { cellPos = it.positionInRoot() }
    if (blurred == null) return positioned.background(Color.Gray.copy(alpha = 0.35f))
    return positioned.drawBehind {
        if (cardSize.width <= 0f || cardSize.height <= 0f) return@drawBehind
        val scale = max(cardSize.width / blurred.width, cardSize.height / blurred.height)
        val dstW = blurred.width * scale
        val dstH = blurred.height * scale
        translate(
            left = cardPos.x - cellPos.x + (cardSize.width - dstW) / 2f,
            top = cardPos.y - cellPos.y + (cardSize.height - dstH) / 2f,
        ) {
            drawImage(
                image = blurred,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(blurred.width, blurred.height),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(dstW.roundToInt(), dstH.roundToInt()),
                filterQuality = FilterQuality.Medium,
            )
        }
        drawRect(Color.Black.copy(alpha = 0.58f))
    }
}

/**
 * Thin frame drawn OUTSIDE the box (a small gap away from its edge), brighter at the upper left and fading toward the
 * lower right. Put it BEFORE `clip` in the modifier chain, otherwise the clip would cut it off. [corner] null = fully round.
 */
private fun Modifier.vaultOutsideFrame(base: Color, corner: Dp?, gap: Dp, thick: Dp): Modifier =
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@drawWithContent
        val gapPx = gap.toPx()
        val thickPx = thick.toPx()
        val off = gapPx + thickPx / 2f
        val cornerPx = (corner?.toPx() ?: (minOf(w, h) / 2f)) + off
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(base.copy(alpha = 0.85f), base.copy(alpha = 0.3f)),
                start = Offset(-off, -off),
                end = Offset(w + off, h + off),
            ),
            topLeft = Offset(-off, -off),
            size = Size(w + 2f * off, h + 2f * off),
            cornerRadius = CornerRadius(cornerPx),
            style = Stroke(width = thickPx),
        )
    }

/**
 * One line of text: centered when it fits, otherwise it slides to the left and right (with a short pause at each end)
 * so the whole text can be read. Always laid out left to right; the text keeps its own direction.
 */
@Composable
private fun MarqueeLine(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    var containerW by remember { mutableIntStateOf(0) }
    var contentW by remember { mutableIntStateOf(0) }
    val overflow = (contentW - containerW).coerceAtLeast(0)
    val progress = remember { Animatable(0f) }
    LaunchedEffect(overflow) {
        progress.snapTo(0f)
        if (overflow <= 0) return@LaunchedEffect
        val duration = max(900, overflow * 7)
        // One trip there and back, then rest for 10 seconds
        while (true) {
            delay(900)
            progress.animateTo(1f, tween(duration, easing = LinearEasing))
            delay(900)
            progress.animateTo(0f, tween(duration, easing = LinearEasing))
            delay(10_000)
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier.clipToBounds().onSizeChanged { containerW = it.width },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .wrapContentWidth(Alignment.Start, unbounded = true)
                    .onSizeChanged { contentW = it.width }
                    .graphicsLayer { translationX = -progress.value * overflow },
            ) { content() }
        }
    }
}

/**
 * Card drawn for one entry: the picture (if any) faded to 50% behind the title pill and the values.
 *
 * @param label draws a text (the keyboard uses the theme colours, the settings use Material text).
 * @param onField called with the real value when a value is tapped (null: values are not tappable).
 * @param headerEnd extra content at the left of the title row (the settings put their buttons there).
 */
@Composable
fun VaultEntryCard(
    entry: VaultEntryView,
    label: @Composable (text: String, bold: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onField: ((String) -> Unit)? = null,
    onCardNumber: ((String) -> Unit)? = null,
    headerEnd: @Composable () -> Unit = {},
    /** Color of the faint symbol of an entry without a picture (the keyboard panel passes its text color); null = app text color. */
    symbolColor: Color? = null,
) {
    val image = rememberVaultImage(entry.id, entry.hasImage)
    val blurred = rememberVaultBlurred(entry.id, entry.hasImage)
    val shape = RoundedCornerShape(16.dp)
    var cardPos by remember { mutableStateOf(Offset.Zero) }
    var cardSize by remember { mutableStateOf(Size.Zero) }
    // Texts on the dark frosted cells are white (the settings texts follow LocalContentColor)
    val pageFrameColor = androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val frameColor = if (image != null || blurred != null) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val textColor = if (blurred != null) Color.White else androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    val frostedLabel: @Composable (String, Boolean) -> Unit = { t, b ->
        WhiteTextOnFrosted(blurred != null) { label(t, b) }
    }
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(5.dp)
            // The card's own frame lies on the page behind it, so it follows the theme; the frames of the cells and
            // the pill lie on the picture (white)
            .vaultOutsideFrame(pageFrameColor, 16.dp, 2.25.dp, 1.dp)
            .onGloballyPositioned {
                cardPos = it.positionInRoot()
                cardSize = Size(it.size.width.toFloat(), it.size.height.toFloat())
            }
            .clip(shape)
            .background(Color.Gray.copy(alpha = 0.25f)),
    ) {
        if (image != null) {
            Image(
                bitmap = image,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.5f,
                modifier = Modifier.matchParentSize(),
            )
        }
        if (!entry.hasImage) {
            // No picture: a faint symbol (card / person card) in the middle of the right half, behind the cells
            val glyph = if (entry.isLogin) VaultLoginGlyph else VaultCardGlyph
            val glyphColor = (symbolColor ?: pageFrameColor).copy(alpha = 0.12f)
            Box(
                modifier = Modifier.matchParentSize().drawBehind {
                    val side = minOf(size.width * 0.35f, size.height * 0.84f / glyph.height)
                    drawGlyph(glyph, Offset(size.width * 0.75f, size.height * 0.5f - size.height * 0.013f), side, glyphColor)
                },
            )
        }
        Column(
            modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp).padding(10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Title row: always laid out left to right; the pill starts at the right edge and grows to the left
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    headerEnd()
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterEnd) {
                        val arabicName = entry.title.any { it in '\u0600'..'\u06FF' }
                        // The title pill is 30% bigger than the other texts
                        val density = LocalDensity.current
                        val bigger = remember(density) { Density(density.density, density.fontScale * 1.3f) }
                        CompositionLocalProvider(LocalDensity provides bigger, LocalContentColor provides textColor) {
                        Row(
                            modifier = Modifier
                                .vaultOutsideFrame(frameColor, null, 1.9.dp, 0.8.dp)
                                .clip(RoundedCornerShape(50))
                                .vaultCellBackground(blurred, cardPos, cardSize)
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            val badge: @Composable () -> Unit = {
                                if (entry.brand != null) {
                                    // The badge alone is 40% smaller than the title
                                    val small = remember(bigger) { Density(bigger.density, bigger.fontScale * 0.6f) }
                                    CompositionLocalProvider(LocalDensity provides small) {
                                        Box(
                                            modifier = Modifier
                                                .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                                                .padding(horizontal = 4.dp, vertical = 0.dp),
                                        ) { frostedLabel(entry.brand, false) }
                                    }
                                }
                            }
                            // Arabic name: badge at the left of the text; other names: badge at the right
                            if (arabicName) badge()
                            // One line only: a very long name is cut at the pill edge instead of wrapping
                            Box(modifier = Modifier.weight(1f, fill = false).clipToBounds()) {
                                Box(modifier = Modifier.wrapContentWidth(align = Alignment.Start, unbounded = true)) {
                                    frostedLabel(entry.title, true)
                                }
                            }
                            if (!arabicName) badge()
                        }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                entry.fields.forEach { field ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .vaultOutsideFrame(frameColor, 10.dp, 1.9.dp, 0.8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .vaultCellBackground(blurred, cardPos, cardSize)
                            .let {
                                if (onField != null) {
                                    it.clickable {
                                        if (field.isCardNumber && onCardNumber != null) onCardNumber(entry.id) else onField(field.value)
                                    }
                                } else it
                            }
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides textColor) {
                            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                MarqueeLine(Modifier.fillMaxWidth()) { frostedLabel(field.caption, false) }
                                MarqueeLine(Modifier.fillMaxWidth()) { frostedLabel(field.shown, false) }
                            }
                        }
                    }
                }
            }
        }
    }
}
