/*
 * Copyright (C) 2025 The FlorisBoard Contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package dev.patrickgold.florisboard.app

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

private val Teal = Color(0xFF4CB6AC)
private const val PageCount = 5

private fun seg(t: Float, a: Float, b: Float): Float {
    val x = ((t - a) / (b - a)).coerceIn(0f, 1f)
    return x * x * (3f - 2f * x)
}

private fun mix(a: Float, b: Float, f: Float) = a + (b - a) * f

@Composable
private fun rememberLoop(durationMs: Int): Float {
    val transition = rememberInfiniteTransition(label = "intro")
    val t by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(durationMs, easing = LinearEasing), RepeatMode.Restart),
        label = "introLoop",
    )
    return t
}

/**
 * The introduction shown once after the setup: five swipeable screens with animated pictures. [onFinish] is called by
 * "Start" and by "Skip".
 */
@Composable
fun UiIntroScreen(onFinish: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { PageCount })
    val scope = rememberCoroutineScope()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    BackHandler {
        if (pagerState.currentPage > 0) {
            scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) }
        } else {
            onFinish()
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .pointerInput(Unit) { /* swallow touches */ }
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        val last = pagerState.currentPage == PageCount - 1
        Box(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp).height(32.dp),
            contentAlignment = Alignment.CenterEnd,
        ) {
            Text(
                modifier = Modifier
                    .alpha(if (last) 0f else 1f)
                    .clickable(enabled = !last, onClick = onFinish)
                    .padding(8.dp),
                text = stringRes(R.string.ui__intro__skip),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
            )
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth(),
        ) { page ->
            val pageOffset = (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
            IntroPage(page = page, pageOffset = pageOffset)
        }
        // Dots: the active one stretches
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(PageCount) { i ->
                val selected = pagerState.currentPage == i
                val width by animateDpAsState(if (selected) 24.dp else 8.dp, tween(250), label = "dotWidth")
                val color by animateColorAsState(
                    if (selected) Teal else MaterialTheme.colorScheme.outlineVariant,
                    tween(250),
                    label = "dotColor",
                )
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .height(8.dp)
                        .width(width)
                        .clip(CircleShape)
                        .background(color),
                )
            }
        }
        val page = pagerState.currentPage
        val next: @Composable () -> Unit = {
            PillButton(
                text = stringRes(if (page == PageCount - 1) R.string.ui__intro__start else R.string.ui__intro__next),
                filled = true,
                pulse = page == PageCount - 1,
                visible = true,
            ) {
                scope.launch {
                    if (page < PageCount - 1) pagerState.animateScrollToPage(page + 1) else onFinish()
                }
            }
        }
        val prev: @Composable () -> Unit = {
            PillButton(
                text = stringRes(R.string.ui__intro__back),
                filled = false,
                pulse = false,
                visible = page > 0,
            ) {
                scope.launch { if (page > 0) pagerState.animateScrollToPage(page - 1) }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Arabic: "Next" first (right side), like the approved mock; other languages: "Next" on the right
            if (rtl) {
                next()
                prev()
            } else {
                prev()
                next()
            }
        }
    }
}

@Composable
private fun PillButton(text: String, filled: Boolean, pulse: Boolean, visible: Boolean, onClick: () -> Unit) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val pressScale by animateFloatAsState(if (pressed) 0.94f else 1f, tween(120), label = "pressScale")
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (pulse) 1.06f else 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseScale",
    )
    Box(
        modifier = Modifier
            .width(128.dp)
            .alpha(if (visible) 1f else 0f)
            .graphicsLayer {
                val s = pressScale * pulseScale
                scaleX = s
                scaleY = s
            }
            .clip(RoundedCornerShape(50))
            .background(if (filled) Teal else MaterialTheme.colorScheme.surfaceVariant)
            .clickable(interactionSource = source, indication = null, enabled = visible, onClick = onClick)
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = if (filled) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun IntroPage(page: Int, pageOffset: Float) {
    val titles = listOf(
        R.string.ui__intro__title_1,
        R.string.ui__intro__title_2,
        R.string.ui__intro__title_3,
        R.string.ui__intro__title_4,
        R.string.ui__intro__title_5,
    )
    val texts = listOf(
        R.string.ui__intro__text_1,
        R.string.ui__intro__text_2,
        R.string.ui__intro__text_3,
        R.string.ui__intro__text_4,
    )
    val backdrops = listOf(
        Brush.linearGradient(listOf(Color(0xFFDFF3F1), Color(0xFFBFE3DF))),
        Brush.linearGradient(listOf(Color(0xFFE7E3FB), Color(0xFFCFC8F3))),
        Brush.linearGradient(listOf(Color(0xFFE9ECF1), Color(0xFFD3D8E2))),
        Brush.linearGradient(listOf(Color(0xFFFF9A76), Color(0xFFFF6F91))),
        Brush.linearGradient(listOf(Color(0xFFE6E0FA), Color(0xFFD3CBF3))),
    )
    val t = rememberLoop(if (page == 3) 9000 else 5200)
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .weight(1f)
                .graphicsLayer {
                    // Slight parallax: the picture moves a bit slower than the page and fades while leaving
                    translationX = pageOffset * size.width * 0.3f
                    alpha = (1f - abs(pageOffset) * 0.7f).coerceIn(0f, 1f)
                    val s = 1f - abs(pageOffset).coerceAtMost(1f) * 0.08f
                    scaleX = s
                    scaleY = s
                }
                .clip(RoundedCornerShape(28.dp))
                .background(backdrops[page]),
        ) {
            when (page) {
                0 -> IllustrationSecure(t)
                1 -> IllustrationWallet(t)
                2 -> IllustrationKeys(t)
                3 -> IllustrationThemes(t)
                else -> IllustrationThanks(t)
            }
        }
        Column(
            modifier = Modifier.graphicsLayer {
                alpha = (1f - abs(pageOffset) * 1.4f).coerceIn(0f, 1f)
                translationY = abs(pageOffset) * 40f
            },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringRes(titles[page]),
                fontSize = 21.sp,
                lineHeight = 30.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (page < PageCount - 1) {
                Spacer(Modifier.height(10.dp))
                Text(
                    text = stringRes(texts[page]),
                    fontSize = 15.sp,
                    lineHeight = 22.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

/** Runs [block] in a 250 x 290 design space that is fitted and centered in the canvas. */
private fun DrawScope.designSpace(block: DrawScope.() -> Unit) {
    val s = minOf(size.width / 250f, size.height / 290f)
    translate(left = (size.width - 250f * s) / 2f, top = (size.height - 290f * s) / 2f) {
        scale(scaleX = s, scaleY = s, pivot = Offset.Zero) {
            block()
        }
    }
}

private fun DrawScope.rr(x: Float, y: Float, w: Float, h: Float, r: Float, color: Color, alpha: Float = 1f) {
    drawRoundRect(
        color = color.copy(alpha = color.alpha * alpha),
        topLeft = Offset(x, y),
        size = Size(w, h),
        cornerRadius = CornerRadius(r, r),
    )
}

private fun DrawScope.label(
    measurer: TextMeasurer,
    text: String,
    cx: Float,
    cy: Float,
    units: Float,
    color: Color,
    unitSp: Float,
) {
    val layout = measurer.measure(
        text = text,
        style = TextStyle(color = color, fontSize = (units * unitSp).sp, fontWeight = FontWeight.Bold),
    )
    drawText(layout, topLeft = Offset(cx - layout.size.width / 2f, cy - layout.size.height / 2f))
}

// ---------------------------------------------------------------------------------------------------------------------
// 1: safe, no internet
// ---------------------------------------------------------------------------------------------------------------------

@Composable
private fun IllustrationSecure(t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        designSpace {
            // Pulsing rings around the shield
            for (k in 0..2) {
                val p = (t + k / 3f) % 1f
                drawCircle(
                    color = Teal.copy(alpha = (1f - p) * 0.35f),
                    radius = mix(40f, 120f, p),
                    center = Offset(125f, 150f),
                    style = Stroke(width = 2f),
                )
            }
            val shield = Path().apply {
                moveTo(125f, 64f)
                lineTo(186f, 88f)
                lineTo(186f, 146f)
                cubicTo(186f, 190f, 158f, 218f, 125f, 232f)
                cubicTo(92f, 218f, 64f, 190f, 64f, 146f)
                lineTo(64f, 88f)
                close()
            }
            drawPath(shield, Color.White)
            drawPath(shield, Teal, style = Stroke(width = 5f, join = StrokeJoin.Round))
            // The lock closes, then opens again slowly
            val closed = seg(t, 0.05f, 0.2f) * (1f - seg(t, 0.9f, 1f))
            val lift = (1f - closed) * 12f
            drawArc(
                color = Teal,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(108f, 111f - lift),
                size = Size(34f, 34f),
                style = Stroke(width = 7f, cap = StrokeCap.Round),
            )
            drawLine(Teal, Offset(108f, 128f - lift), Offset(108f, 141f), 7f, StrokeCap.Round)
            drawLine(Teal, Offset(142f, 128f - lift), Offset(142f, 141f), 7f, StrokeCap.Round)
            rr(100f, 140f, 50f, 40f, 9f, Teal)
            drawCircle(Color.White, 5f, Offset(125f, 158f))
            // The internet badge gets crossed out
            val gray = Color(0xFF6B6F76)
            drawCircle(Color.White, 26f, Offset(176f, 40f))
            drawArc(gray, 225f, 90f, false, Offset(158f, 29f), Size(36f, 36f), style = Stroke(4f, cap = StrokeCap.Round))
            drawArc(gray, 225f, 90f, false, Offset(165f, 36f), Size(22f, 22f), style = Stroke(4f, cap = StrokeCap.Round))
            drawCircle(gray, 3f, Offset(176f, 50f))
            val slash = seg(t, 0.3f, 0.5f) * (1f - seg(t, 0.92f, 1f))
            if (slash > 0.01f) {
                drawLine(
                    color = Color(0xFFE5484D),
                    start = Offset(159f, 23f),
                    end = Offset(mix(159f, 193f, slash), mix(23f, 57f, slash)),
                    strokeWidth = 5f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 2: encrypted wallet
// ---------------------------------------------------------------------------------------------------------------------

@Composable
private fun IllustrationWallet(t: Float) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val unitSp = 1f / (density.density * density.fontScale)
    Canvas(modifier = Modifier.fillMaxSize()) {
        designSpace {
            val bob = sin(2f * PI.toFloat() * t) * 5f
            val purple = Color(0xFF4A3FB0)
            val dy = 46f
            // The two fields fill in one after the other, then empty again at the end of the loop
            val fadeOut = 1f - seg(t, 0.9f, 1f)
            val typed = seg(t, 0.25f, 0.45f)
            val dots = seg(t, 0.5f, 0.7f)
            val userText = "username"
            val userShown = (typed * userText.length).toInt().coerceIn(0, userText.length)
            val dotsShown = (dots * 7f).toInt().coerceIn(0, 7)
            val userDone = typed >= 1f
            val passDone = dots >= 1f
            fun field(y: Float, placeholder: String, content: String, done: Boolean) {
                val edge = if (done) Teal else Color(0xFFC9C2EE)
                rr(34f, y, 182f, 34f, 17f, edge)
                rr(36f, y + 2f, 178f, 30f, 15f, Color.White)
                val shown = content.isNotEmpty()
                val text = if (shown) content else placeholder
                val color = if (shown) Color(0xFF333333) else Color(0xFF9A94C4)
                val layout = measurer.measure(
                    text = text,
                    style = TextStyle(color = color.copy(alpha = if (shown) fadeOut else 1f), fontSize = (15f * unitSp).sp),
                )
                drawText(layout, topLeft = Offset(48f, y + 17f - layout.size.height / 2f))
            }
            field(20f, "user name", userText.take(userShown), userDone)
            field(62f, "password", "\u2022".repeat(dotsShown), passDone)
            // The back card sways, the front card floats
            rotate(degrees = -9f + sin(2f * PI.toFloat() * t) * 3f, pivot = Offset(125f, 150f + dy)) {
                rr(34f, 92f + dy + bob * 0.5f, 170f, 106f, 16f, Color(0xFF8F86D9))
            }
            rr(46f, 100f + dy + bob, 170f, 106f, 16f, purple)
            rr(62f, 122f + dy + bob, 30f, 22f, 5f, Color(0xFFF2C94C))
            for (k in 0..3) rr(62f + 28f * k, 162f + dy + bob, 22f, 7f, 3f, Color.White, 0.85f)
            rr(62f, 182f + dy + bob, 60f, 6f, 3f, Color.White, 0.5f)
            // The fingerprint sits in the white badge: it glows and sends out a ring
            val center = Offset(196f, 244f + bob)
            val pop = 1f + 0.1f * sin(PI.toFloat() * seg(t, 0.15f, 0.3f))
            val ring = (t * 2f) % 1f
            drawCircle(purple.copy(alpha = (1f - ring) * 0.4f), mix(34f, 56f, ring), center, style = Stroke(2f))
            scale(scaleX = pop, scaleY = pop, pivot = center) {
                drawCircle(Color.White, 34f, center)
                val glow = 0.45f + 0.55f * (0.5f + 0.5f * sin(4f * PI.toFloat() * t))
                val c = purple.copy(alpha = glow)
                // Ridges of a real fingerprint: nested arches with legs of different lengths
                val cx = center.x
                val cy = center.y - 2f
                val ridges = listOf(
                    Triple(4f, 13f, 15f),
                    Triple(9f, 10f, 17f),
                    Triple(14f, 7f, 11f),
                    Triple(19f, 4f, 9f),
                )
                for ((r, legL, legR) in ridges) {
                    val ridge = Path().apply {
                        moveTo(cx - r, cy + legL)
                        lineTo(cx - r, cy)
                        arcTo(Rect(cx - r, cy - r, cx + r, cy + r), 180f, 180f, false)
                        lineTo(cx + r, cy + legR)
                    }
                    drawPath(ridge, c, style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
                drawCircle(c, 1.6f, Offset(cx, cy + 4f))
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 3: customizable keys
// ---------------------------------------------------------------------------------------------------------------------

private fun cursorAt(t: Float): Offset {
    val frames = listOf(
        Triple(0f, 230f, 262f),
        Triple(0.28f, 158f, 70f),
        Triple(0.36f, 158f, 70f),
        Triple(0.46f, 74f, 130f),
        Triple(0.55f, 74f, 130f),
        Triple(0.66f, 158f, 130f),
        Triple(0.75f, 158f, 130f),
        Triple(0.9f, 230f, 262f),
        Triple(1f, 230f, 262f),
    )
    for (i in 0 until frames.size - 1) {
        val a = frames[i]
        val b = frames[i + 1]
        if (t <= b.first) {
            val f = ((t - a.first) / (b.first - a.first)).coerceIn(0f, 1f)
            val s = f * f * (3f - 2f * f)
            return Offset(mix(a.second, b.second, s), mix(a.third, b.third, s))
        }
    }
    return Offset(frames.last().second, frames.last().third)
}

@Composable
private fun IllustrationKeys(t: Float) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val unitSp = 1f / (density.density * density.fontScale)
    Canvas(modifier = Modifier.fillMaxSize()) {
        designSpace {
            val fade = 1f - seg(t, 0.94f, 1f)
            val dark = Color(0xFF333333)
            // One key: pops in (scale), everything else is drawn by the caller
            fun appear(i: Int) = seg(t, i * 0.012f, 0.08f + i * 0.012f)
            fun key(i: Int, x: Float, y: Float, w: Float, h: Float, color: Color, text: String, textColor: Color) {
                val a = appear(i)
                if (a <= 0.01f || fade <= 0.01f) return
                scale(scaleX = a, scaleY = a, pivot = Offset(x + w / 2f, y + h / 2f)) {
                    rr(x, y, w, h, 12f, color, fade)
                    label(measurer, text, x + w / 2f, y + h / 2f, 22f, textColor.copy(alpha = fade), unitSp)
                }
            }
            val orange = (seg(t, 0.3f, 0.4f) - seg(t, 0.85f, 0.92f)).coerceIn(0f, 1f)
            val merge = (seg(t, 0.46f, 0.58f) - seg(t, 0.85f, 0.92f)).coerceIn(0f, 1f)
            val delete = (seg(t, 0.66f, 0.78f) - seg(t, 0.85f, 0.92f)).coerceIn(0f, 1f)
            // Row 1
            key(0, 22f, 40f, 48f, 52f, Color.White, "ق", dark)
            key(1, 78f, 40f, 48f, 52f, Color.White, "ف", dark)
            key(2, 134f, 40f, 48f, 52f, lerp(Color.White, Color(0xFFFF8A65), orange), "غ", lerp(dark, Color.White, orange))
            key(3, 190f, 40f, 48f, 52f, Color.White, "ع", dark)
            // Row 2: two keys are merged into one, one key is deleted
            if (merge < 0.99f) {
                val a = 1f - merge
                key(4, 22f, 100f, 48f, 52f, Color.White.copy(alpha = a), "س", dark.copy(alpha = a))
                key(5, 78f, 100f, 48f, 52f, Color.White.copy(alpha = a), "ش", dark.copy(alpha = a))
            }
            if (merge > 0.01f) {
                key(4, 22f, 100f, 104f, 52f, Teal.copy(alpha = merge), "س + ش", Color.White.copy(alpha = merge))
            }
            key(6, 134f, 100f, 48f, 52f, Color.White.copy(alpha = 1f - delete), "ك", dark.copy(alpha = 1f - delete))
            if (delete > 0.01f && fade > 0.01f) {
                drawRoundRect(
                    color = Color(0xFFE5484D).copy(alpha = delete * fade),
                    topLeft = Offset(134f, 100f),
                    size = Size(48f, 52f),
                    cornerRadius = CornerRadius(12f, 12f),
                    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f))),
                )
                val x = Color(0xFFE5484D).copy(alpha = delete * fade)
                drawLine(x, Offset(148f, 116f), Offset(168f, 136f), 4f, StrokeCap.Round)
                drawLine(x, Offset(168f, 116f), Offset(148f, 136f), 4f, StrokeCap.Round)
            }
            key(7, 190f, 100f, 48f, 52f, Color(0xFF6C63D9), "ي", Color.White)
            // Row 3
            key(8, 22f, 160f, 48f, 52f, Color(0xFFF2C94C), "ب", dark)
            key(9, 78f, 160f, 48f, 52f, Color.White, "ل", dark)
            key(10, 134f, 160f, 104f, 52f, Color.White, "ا", dark)
            // The finger that edits the keys
            val c = cursorAt(t)
            drawCircle(Color.White.copy(alpha = 0.92f * fade), 15f, c)
            drawCircle(Teal.copy(alpha = fade), 15f, c, style = Stroke(3f))
        }
    }
}

// ---------------------------------------------------------------------------------------------------------------------
// 4: themes
// ---------------------------------------------------------------------------------------------------------------------

private val ThemeSkies = listOf(
    listOf(Color(0xFFFF9A76), Color(0xFFFF6F91), Color(0xFF5B4BB7)),
    listOf(Color(0xFF6DD5FA), Color(0xFF2193B0), Color(0xFF1B3A6B)),
    listOf(Color(0xFFA8E063), Color(0xFF56AB2F), Color(0xFF1D4E3A)),
)
// The numbered keys change through these colors, each key starting at a different place
private val KeyColors = listOf(
    Color(0xFF2FB36A), Color(0xFFF2994A), Color(0xFFEB5C8A), Color(0xFF4FA3F7), Color(0xFF9B6BE0), Color(0xFFE8C547),
)
private val ThemeAccents = listOf(Color(0xFF4CB6AC), Color(0xFFFF5C8A), Color(0xFF56AB2F))

// ---------------------------------------------------------------------------------------------------------------------
// 5: thank you
// ---------------------------------------------------------------------------------------------------------------------

private val SparklePoints = listOf(
    Offset(30f, 50f), Offset(220f, 62f), Offset(40f, 232f), Offset(214f, 218f),
    Offset(125f, 14f), Offset(10f, 145f), Offset(240f, 145f),
)
private val SparkleColors = listOf(Color(0xFFF2C94C), Color(0xFFEB5C8A), Color(0xFF4FB6AC), Color(0xFF7B6FE0))

@Composable
private fun IllustrationThanks(t: Float) {
    // The logo pops in once (with a small bounce) when the screen is shown, then floats slowly
    val pop = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        pop.animateTo(1f, spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessLow))
    }
    val purple = Color(0xFF7B6FE0)
    Box(modifier = Modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            designSpace {
                val shown = pop.value.coerceIn(0f, 1f)
                // Rings of light spread from the logo
                for (k in 0..2) {
                    val ph = (t * 1.5f + k / 3f) % 1f
                    drawCircle(
                        purple.copy(alpha = (1f - ph) * 0.35f * shown), mix(60f, 125f, ph), Offset(125f, 145f),
                        style = Stroke(2.5f),
                    )
                }
                // Little stars twinkle around it
                SparklePoints.forEachIndexed { k, c ->
                    val tw = 0.5f + 0.5f * sin(2f * PI.toFloat() * (t * 2f + k * 0.23f))
                    val r = (3f + 7f * tw) * shown
                    val star = Path().apply {
                        moveTo(c.x, c.y - r)
                        lineTo(c.x + r * 0.3f, c.y - r * 0.3f)
                        lineTo(c.x + r, c.y)
                        lineTo(c.x + r * 0.3f, c.y + r * 0.3f)
                        lineTo(c.x, c.y + r)
                        lineTo(c.x - r * 0.3f, c.y + r * 0.3f)
                        lineTo(c.x - r, c.y)
                        lineTo(c.x - r * 0.3f, c.y - r * 0.3f)
                        close()
                    }
                    drawPath(star, SparkleColors[k % SparkleColors.size].copy(alpha = tw * shown))
                }
            }
        }
        Image(
            painter = painterResource(R.drawable.ui_splash_logo),
            contentDescription = null,
            modifier = Modifier
                .align(Alignment.Center)
                .fillMaxWidth(0.62f)
                .aspectRatio(1f)
                .graphicsLayer {
                    val s = pop.value.coerceAtLeast(0f)
                    scaleX = s
                    scaleY = s
                    translationY = sin(2f * PI.toFloat() * t) * 6.dp.toPx()
                },
        )
    }
}

@Composable
private fun IllustrationThemes(t: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        // The picture changes every third of the loop (the change itself takes the last quarter of each third)
        val scaled = t * 3f
        val index = scaled.toInt().coerceAtMost(2)
        val blend = seg(scaled - index, 0.75f, 1f)
        val next = (index + 1) % 3
        val sky = List(3) { lerp(ThemeSkies[index][it], ThemeSkies[next][it], blend) }
        val accent = lerp(ThemeAccents[index], ThemeAccents[next], blend)
        drawRect(Brush.verticalGradient(sky))
        designSpace {
            val bob = sin(2f * PI.toFloat() * t * 3f) * 4f
            drawCircle(Color(0xFFFFE29A), 34f, Offset(190f, 70f + bob))
            val mountains = Path().apply {
                moveTo(0f, 190f)
                lineTo(70f, 110f)
                lineTo(120f, 165f)
                lineTo(170f, 100f)
                lineTo(250f, 190f)
                lineTo(250f, 290f)
                lineTo(0f, 290f)
                close()
            }
            drawPath(mountains, sky[2].copy(alpha = 0.75f))
            // The glass keys
            val keys = listOf(
                Rect(22f, 170f, 70f, 216f),
                Rect(78f, 170f, 126f, 216f),
                Rect(134f, 170f, 182f, 216f),
                Rect(190f, 170f, 228f, 216f),
                Rect(22f, 224f, 228f, 264f),
            )
            val shape = Path()
            keys.forEachIndexed { i, r ->
                shape.addRoundRect(RoundRect(r, CornerRadius(12f, 12f)))
                val fill = if (i == 3) {
                    accent
                } else {
                    val ks = t * 6f
                    val ki = ks.toInt().coerceAtMost(5)
                    val kb = seg(ks - ki, 0.6f, 1f)
                    val from = KeyColors[(ki + i * 2) % KeyColors.size]
                    val to = KeyColors[(ki + 1 + i * 2) % KeyColors.size]
                    lerp(from, to, kb).copy(alpha = 0.8f)
                }
                drawRoundRect(fill, r.topLeft, r.size, CornerRadius(12f, 12f))
                drawRoundRect(
                    Color.White.copy(alpha = 0.55f), r.topLeft, r.size, CornerRadius(12f, 12f), style = Stroke(2f),
                )
            }
            // A band of light sweeps over the keys
            val bx = mix(-40f, 290f, (t * 3f) % 1f)
            clipPath(shape) {
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.4f), Color.Transparent),
                        start = Offset(bx - 22f, 170f),
                        end = Offset(bx + 22f, 214f),
                    ),
                    topLeft = Offset(0f, 160f),
                    size = Size(250f, 120f),
                )
            }
            // The picture to choose from
            translate(left = 36f, top = 40f - abs(bob)) {
                rr(0f, 0f, 52f, 40f, 8f, Color.White)
                val hills = Path().apply {
                    moveTo(6f, 34f)
                    lineTo(20f, 18f)
                    lineTo(30f, 28f)
                    lineTo(38f, 20f)
                    lineTo(48f, 34f)
                    close()
                }
                drawPath(hills, accent)
                drawCircle(Color(0xFFF2C94C), 5f, Offset(38f, 12f))
            }
        }
    }
}
