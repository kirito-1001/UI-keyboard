/*
 * UI Keyboard: the slider used everywhere in the app.
 *
 * A thick pill track whose filled part is one solid color, exactly the app color (colorScheme.primary). No thumb and
 * no glow: the end of the filled part follows the finger, and the slider can be dragged or tapped anywhere. It always
 * runs left to right (more = right), in every language.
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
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
                // Filled part: the app color, unchanged
                drawRoundRect(
                    color = primary,
                    topLeft = Offset(0f, top),
                    size = Size(fillW, trackH),
                    cornerRadius = radius,
                )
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
