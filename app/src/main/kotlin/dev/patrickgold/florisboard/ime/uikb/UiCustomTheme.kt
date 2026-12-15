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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.ime.text.key.KeyCode
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

/** The places of a custom theme which can get a picture. */
enum class UiCustomSlot {
    BACKGROUND, LETTERS, SYMBOLS, ENTER, DELETE, LANGUAGE, SPACE, SHIFT, EDIT, LOGO, SUGGEST
}

/**
 * A custom theme made of pictures. [images] holds the absolute path of the picture of every slot which has one
 * (the other places keep the plain colors of the base theme), [lightText] chooses white (true) or black letters.
 */
data class UiCustomTheme(
    val id: String,
    val images: Map<UiCustomSlot, String> = emptyMap(),
    val lightText: Boolean = true,
    val name: String = "",
)

/** The pictures of the active custom theme, decoded once and shared by all keys. */
class UiCustomLoaded(val theme: UiCustomTheme, val images: Map<UiCustomSlot, ImageBitmap>)

val LocalUiCustomTheme = staticCompositionLocalOf<UiCustomLoaded?> { null }

/** Which picture slot a key uses, or null when the key has no picture slot. */
fun uiCustomSlotFor(code: Int): UiCustomSlot? = when (code) {
    KeyCode.ENTER -> UiCustomSlot.ENTER
    KeyCode.DELETE -> UiCustomSlot.DELETE
    KeyCode.SHIFT -> UiCustomSlot.SHIFT
    KeyCode.SPACE -> UiCustomSlot.SPACE
    KeyCode.LANGUAGE_SWITCH, KeyCode.IME_NEXT_SUBTYPE, KeyCode.SHOW_SUBTYPE_PICKER -> UiCustomSlot.LANGUAGE
    KeyCode.VIEW_CHARACTERS, KeyCode.VIEW_SYMBOLS, KeyCode.VIEW_SYMBOLS2,
    KeyCode.VIEW_NUMERIC, KeyCode.VIEW_NUMERIC_ADVANCED -> UiCustomSlot.SYMBOLS
    KeyCode.SUGGESTIONS_TOGGLE -> UiCustomSlot.SUGGEST
    else -> if (code > KeyCode.SPACE) UiCustomSlot.LETTERS else null
}

/** The base colors under the pictures: dark keys for white letters, light keys for black letters. */
fun uiCustomBackground(lightText: Boolean): Color = if (lightText) Color(0xFF273238) else Color(0xFFEBEFF2)
fun uiCustomKeyColor(lightText: Boolean): Color = if (lightText) Color(0xFF3B464C) else Color(0xFFC9CED1)

/** The saved custom themes (a small JSON file in the private app storage) and their pictures. */
object UiCustomThemes {
    private const val DirName = "ui_custom_themes"
    private const val FileName = "themes.json"

    val themes = mutableStateOf<List<UiCustomTheme>>(emptyList())
    private var loaded = false

    private fun dir(context: Context): File = File(context.applicationContext.filesDir, DirName).apply { mkdirs() }

    /** Reads the file once. Call it off the main thread. */
    @Synchronized
    fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        themes.value = read(context)
        cleanup(context)
    }

    fun find(id: String): UiCustomTheme? = themes.value.find { it.id == id }

    fun newId(): String = System.currentTimeMillis().toString()

    /** Adds or replaces [theme] and writes the file. Call it off the main thread. */
    @Synchronized
    fun save(context: Context, theme: UiCustomTheme) {
        val old = themes.value
        val list = if (old.any { it.id == theme.id }) {
            old.map { if (it.id == theme.id) theme else it }
        } else {
            old + theme
        }
        write(context, list)
        themes.value = list
        cleanup(context)
    }

    @Synchronized
    fun delete(context: Context, id: String) {
        val list = themes.value.filter { it.id != id }
        write(context, list)
        themes.value = list
        cleanup(context)
    }

    /** Deletes every saved theme (used by "erase, then restore"). */
    @Synchronized
    fun deleteAll(context: Context) {
        ensureLoaded(context)
        write(context, emptyList())
        themes.value = emptyList()
        cleanup(context)
    }

    /** Removes the pictures which no saved theme uses any more (left behind by discarded edits). */
    private fun cleanup(context: Context) {
        val used = themes.value.flatMap { it.images.values }.toSet()
        dir(context).listFiles()?.forEach { file ->
            if (file.name != FileName && file.absolutePath !in used) file.delete()
        }
    }

    private fun read(context: Context): List<UiCustomTheme> = runCatching {
        val file = File(dir(context), FileName)
        if (!file.exists()) return@runCatching emptyList<UiCustomTheme>()
        val array = JSONObject(file.readText()).getJSONArray("themes")
        (0 until array.length()).mapNotNull { i ->
            val obj = array.getJSONObject(i)
            val images = mutableMapOf<UiCustomSlot, String>()
            val imageObj = obj.optJSONObject("images")
            UiCustomSlot.values().forEach { slot ->
                val path = imageObj?.optString(slot.name, "").orEmpty()
                if (path.isNotBlank() && File(path).exists()) images[slot] = path
            }
            UiCustomTheme(obj.getString("id"), images, obj.optBoolean("light", true), obj.optString("name", ""))
        }
    }.getOrDefault(emptyList())

    private fun write(context: Context, list: List<UiCustomTheme>) {
        val array = JSONArray()
        list.forEach { theme ->
            val images = JSONObject()
            theme.images.forEach { (slot, path) -> images.put(slot.name, path) }
            array.put(
                JSONObject().put("id", theme.id).put("light", theme.lightText).put("name", theme.name).put("images", images),
            )
        }
        val target = File(dir(context), FileName)
        val tmp = File(dir(context), "$FileName.tmp")
        tmp.writeText(JSONObject().put("themes", array).toString())
        if (!tmp.renameTo(target)) {
            target.writeText(tmp.readText())
            tmp.delete()
        }
    }

    /**
     * Decodes the picture behind [uri] (downscaled) and stores it in the private app storage for [themeId] / [slot].
     * Returns the absolute path or null if the file is not a picture. Call it off the main thread.
     */
    fun importImage(context: Context, uri: Uri, themeId: String, slot: UiCustomSlot): String? {
        val maxSide = if (slot == UiCustomSlot.BACKGROUND) 1600 else 512
        return try {
            val bitmap: Bitmap = if (Build.VERSION.SDK_INT >= 28) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri)) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longest = maxOf(info.size.width, info.size.height)
                    if (longest > maxSide) {
                        val scale = maxSide.toFloat() / longest
                        decoder.setTargetSize(
                            (info.size.width * scale).toInt().coerceAtLeast(1),
                            (info.size.height * scale).toInt().coerceAtLeast(1),
                        )
                    }
                }
            } else {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                var sample = 1
                while (maxOf(bounds.outWidth, bounds.outHeight) / sample > maxSide * 2) sample *= 2
                val options = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, options) }
                    ?: return null
            }
            val target = File(dir(context), "${themeId}_${slot.name}_${System.currentTimeMillis()}.jpg")
            target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            target.absolutePath
        } catch (e: Throwable) {
            null
        }
    }

    /** Stores the bytes of a picture received with a shared theme. Returns the absolute path. Call it off the main thread. */
    fun storeImageBytes(context: Context, bytes: ByteArray, themeId: String, slot: UiCustomSlot): String {
        val target = File(dir(context), "${themeId}_${slot.name}_${System.currentTimeMillis()}.jpg")
        target.writeBytes(bytes)
        return target.absolutePath
    }

    /** Stores an already edited picture of [slot]. Returns the absolute path or null. Call it off the main thread. */
    fun saveBitmap(context: Context, bitmap: Bitmap, themeId: String, slot: UiCustomSlot): String? {
        return try {
            val target = File(dir(context), "${themeId}_${slot.name}_${System.currentTimeMillis()}.jpg")
            target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
            target.absolutePath
        } catch (e: Throwable) {
            null
        }
    }
}

/**
 * The picture of a key of the active custom theme (drawn over the key color, under its label), cut to the key shape.
 * Nothing is drawn when no custom theme is active or the key has no picture.
 */
@Composable
fun BoxScope.UiCustomKeyPicture(code: Int, shape: Shape?, pressed: Boolean, dim: Boolean, hidden: Boolean = false) {
    if (hidden) return
    val slot = uiCustomSlotFor(code) ?: return
    UiCustomSlotPicture(slot, shape, pressed, dim)
}

/**
 * The picture of a slot of the active custom theme (nothing is drawn without one), cut to [shape].
 * [bleed] grows the picture by that much on every side (to cover the inner padding of the element it is drawn in),
 * [alpha] fades it (used for disabled buttons).
 */
@Composable
fun BoxScope.UiCustomSlotPicture(
    slot: UiCustomSlot,
    shape: Shape?,
    pressed: Boolean,
    dim: Boolean = false,
    bleed: Dp = 0.dp,
    alpha: Float = 1f,
) {
    val custom = LocalUiCustomTheme.current ?: return
    val bitmap = custom.images[slot] ?: return
    val bleedModifier = if (bleed > 0.dp) {
        Modifier.layout { measurable, constraints ->
            val b = bleed.roundToPx()
            val placeable = measurable.measure(
                Constraints.fixed(constraints.maxWidth + 2 * b, constraints.maxHeight + 2 * b)
            )
            layout(constraints.maxWidth, constraints.maxHeight) { placeable.place(-b, -b) }
        }
    } else {
        Modifier
    }
    Box(
        modifier = Modifier
            .matchParentSize()
            .then(bleedModifier)
            .clip(shape ?: RoundedCornerShape(8.dp))
            .alpha(alpha),
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            bitmap = bitmap,
            contentDescription = null,
            contentScale = ContentScale.Crop,
        )
        if (dim) Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.35f)))
        if (pressed) Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)))
    }
}
