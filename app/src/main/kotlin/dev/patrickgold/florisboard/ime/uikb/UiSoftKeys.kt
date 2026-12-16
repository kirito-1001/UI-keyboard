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

package dev.patrickgold.florisboard.ime.uikb

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.text.keyboard.TextKeyboard
import dev.patrickgold.jetpref.datastore.model.observeAsState
import kotlin.math.roundToInt

/** The colors of the soft ("neumorphic") look: the glow of the light side and the shade of the dark side of every key. */
class UiSoft(val light: Color, val dark: Color)

/** Set while a soft ready-made theme is active, null otherwise. */
val LocalUiSoftTheme = staticCompositionLocalOf<UiSoft?> { null }

/** The corner size (percent of the shorter key side) of the keys of a soft theme, unless Settings > Key corners is set. */
const val UiSoftKeyPercent = 28

/** Extra space between the keys of a soft theme, so that the shadows have room. */
val UiSoftExtraSpacing = 2.dp

/** The corner percent used for the keys: the user's choice if there is one, else the soft default. */
fun uiSoftKeyPercent(prefPercent: Int): Int =
    if (prefPercent >= 0) (prefPercent / 2).coerceIn(0, 50) else UiSoftKeyPercent

/** Soft shadow pictures, one per key size (a few sizes per keyboard), made once and kept. */
private object UiSoftShadowCache {
    private val cache = HashMap<String, Bitmap>()

    @Synchronized
    fun get(w: Int, h: Int, radius: Float, margin: Int, offset: Float, blur: Float, light: Int, dark: Int): Bitmap {
        val key = "$w,$h,${radius.roundToInt()},$margin,${offset.roundToInt()},${blur.roundToInt()},$light,$dark"
        cache[key]?.let { return it }
        if (cache.size > 40) cache.clear()
        val bitmap = Bitmap.createBitmap(w + 2 * margin, h + 2 * margin, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        paint.maskFilter = BlurMaskFilter(blur, BlurMaskFilter.Blur.NORMAL)
        val rect = RectF(margin.toFloat(), margin.toFloat(), (margin + w).toFloat(), (margin + h).toFloat())
        // Dark side: down and to the right
        paint.color = dark
        canvas.save()
        canvas.translate(offset, offset)
        canvas.drawRoundRect(rect, radius, radius, paint)
        canvas.restore()
        // Light side: up and to the left
        paint.color = light
        canvas.save()
        canvas.translate(-offset, -offset)
        canvas.drawRoundRect(rect, radius, radius, paint)
        canvas.restore()
        cache[key] = bitmap
        return bitmap
    }
}

/**
 * Draws the soft shadow and glow of every key of [keyboard] behind the keys (the keys draw their own faces over it, so
 * the shadows only show between the keys). A pressed key has none (it looks pressed in).
 */
@Composable
fun UiSoftShadowLayer(keyboard: TextKeyboard, soft: UiSoft, layoutKey: Any) {
    // [layoutKey] changes whenever the keys are laid out again, so that the shadows are drawn again at the new places
    val prefs by FlorisPreferenceStore
    val corner by prefs.keyboard.keyCornerPercent.observeAsState()
    val percent = uiSoftKeyPercent(corner)
    val lightArgb = soft.light.copy(alpha = 0.95f).toArgb()
    val darkArgb = soft.dark.copy(alpha = 0.80f).toArgb()
    Canvas(modifier = Modifier.fillMaxSize()) {
        val offset = 3.dp.toPx()
        val blur = 5.dp.toPx()
        val margin = (offset + blur * 1.7f).toInt() + 1
        val keys = keyboard.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            if (!key.isVisible || key.isPressed) continue
            val bounds = key.visibleBounds
            val w = bounds.width.roundToInt()
            val h = bounds.height.roundToInt()
            if (w < 8 || h < 8) continue
            val radius = percent / 100f * minOf(bounds.width, bounds.height)
            val bitmap = UiSoftShadowCache.get(w, h, radius, margin, offset, blur, lightArgb, darkArgb)
            drawImage(
                image = bitmap.asImageBitmap(),
                topLeft = Offset(bounds.left - margin, bounds.top - margin),
            )
        }
    }
}
