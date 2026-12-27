/*
 * UI Keyboard: the slider used everywhere in the app.
 *
 * A thick pill track whose filled part is a soft gradient made from the app color (colorScheme.primary) with a glow
 * at its end and a white hollow bead near the end of the fill. The slider can be dragged or tapped anywhere. It always runs left to right (more = right), in every language.
 */

package dev.patrickgold.jetpref.datastore.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

private val UiSliderTrackHeight = 22.dp
private val UiSliderHeight = 38.dp

@Composable
fun UiSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    enabled: Boolean = true,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val primary = MaterialTheme.colorScheme.primary
    val inactive = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.16f)
    // Light gradient made from the app color: a little darker at the start, a little lighter at the end
    val startColor = remember(primary) { uiSliderShift(primary, -14f, 0.93f, 1f) }
    val endColor = remember(primary) { uiSliderShift(primary, 12f, 0.85f, 1.1f) }
    val currentChange by rememberUpdatedState(onValueChange)
    val currentFinished by rememberUpdatedState(onValueChangeFinished)
    val currentRange by rememberUpdatedState(valueRange)
    val currentSteps by rememberUpdatedState(steps)
    val currentEnabled by rememberUpdatedState(enabled)

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .height(UiSliderHeight)
                .graphicsLayer { alpha = if (currentEnabled) 1f else 0.38f }
                .pointerInput(Unit) {
                    val trackPx = UiSliderTrackHeight.toPx()
                    detectTapGestures { offset ->
                        if (currentEnabled) {
                            currentChange(
                                uiSliderPick(offset.x, size.width.toFloat(), trackPx, currentRange, currentSteps),
                            )
                            currentFinished?.invoke()
                        }
                    }
                }
                .pointerInput(Unit) {
                    val trackPx = UiSliderTrackHeight.toPx()
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            if (currentEnabled) {
                                currentChange(
                                    uiSliderPick(offset.x, size.width.toFloat(), trackPx, currentRange, currentSteps),
                                )
                            }
                        },
                        onDragEnd = { if (currentEnabled) currentFinished?.invoke() },
                        onDragCancel = { if (currentEnabled) currentFinished?.invoke() },
                        onHorizontalDrag = { change, _ ->
                            if (currentEnabled) {
                                change.consume()
                                currentChange(
                                    uiSliderPick(
                                        change.position.x, size.width.toFloat(), trackPx, currentRange, currentSteps,
                                    ),
                                )
                            }
                        },
                    )
                },
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackH = UiSliderTrackHeight.toPx()
                val top = (size.height - trackH) / 2f
                val span = valueRange.endInclusive - valueRange.start
                val frac = if (span > 0f) ((value - valueRange.start) / span).coerceIn(0f, 1f) else 0f
                val fillW = trackH + frac * (size.width - trackH)
                val radius = CornerRadius(trackH / 2f)
                // Grey rest of the track
                drawRoundRect(
                    color = inactive,
                    topLeft = Offset(0f, top),
                    size = Size(size.width, trackH),
                    cornerRadius = radius,
                )
                // Soft glow around the filled part (stacked, growing, faint rounded rectangles)
                val step = 0.64.dp.toPx()
                for (i in 6 downTo 1) {
                    val g = i * step
                    drawRoundRect(
                        color = endColor.copy(alpha = 0.045f),
                        topLeft = Offset(-g, top - g),
                        size = Size(fillW + 2f * g, trackH + 2f * g),
                        cornerRadius = CornerRadius(trackH / 2f + g),
                    )
                }
                // Filled part with the gradient
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(startColor, endColor),
                        startX = 0f,
                        endX = fillW,
                    ),
                    topLeft = Offset(0f, top),
                    size = Size(fillW, trackH),
                    cornerRadius = radius,
                )
                // The white hollow bead (34 x 18dp, 5dp ring) inside the end of the filled part, with a soft shadow
                val beadW = 34.dp.toPx()
                val beadH = 18.dp.toPx()
                val ring = 5.dp.toPx()
                val beadLeft = fillW - 4.dp.toPx() - beadW
                val beadTop = top + (trackH - beadH) / 2f
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.20f),
                    topLeft = Offset(beadLeft, beadTop + 1.5.dp.toPx()),
                    size = Size(beadW, beadH),
                    cornerRadius = CornerRadius(beadH / 2f),
                )
                val beadPath = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRoundRect(
                        RoundRect(
                            left = beadLeft, top = beadTop, right = beadLeft + beadW, bottom = beadTop + beadH,
                            cornerRadius = CornerRadius(beadH / 2f),
                        ),
                    )
                    val hole = beadH - 2f * ring
                    addRoundRect(
                        RoundRect(
                            left = beadLeft + ring + 2.dp.toPx(), top = beadTop + ring,
                            right = beadLeft + beadW - ring - 2.dp.toPx(), bottom = beadTop + beadH - ring,
                            cornerRadius = CornerRadius(hole / 2f),
                        ),
                    )
                }
                drawPath(beadPath, Color.White)
            }
        }
    }
}

/** Value under the finger: the end of the filled part follows the finger, snapped to the steps if there are any. */
private fun uiSliderPick(
    x: Float,
    width: Float,
    trackPx: Float,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
): Float {
    val usable = (width - trackPx).coerceAtLeast(1f)
    var frac = ((x - trackPx / 2f) / usable).coerceIn(0f, 1f)
    if (steps > 0) {
        val count = steps + 1
        frac = (frac * count).roundToInt() / count.toFloat()
    }
    return range.start + frac * (range.endInclusive - range.start)
}

/** Shifts the hue of [c] by [hueShift] degrees and multiplies its saturation / brightness. */
private fun uiSliderShift(c: Color, hueShift: Float, saturation: Float, brightness: Float): Color {
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(c.toArgb(), hsv)
    hsv[0] = (hsv[0] + hueShift + 360f) % 360f
    hsv[1] = (hsv[1] * saturation).coerceIn(0f, 1f)
    hsv[2] = (hsv[2] * brightness + if (brightness > 1f) 0.03f else 0f).coerceIn(0f, 1f)
    return Color(android.graphics.Color.HSVToColor(hsv))
}
