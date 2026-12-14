/*
 * Copyright (C) 2021-2025 The FlorisBoard Contributors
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

package dev.patrickgold.florisboard.app.settings.theme

import android.content.Context
import androidx.compose.ui.graphics.Color
import dev.patrickgold.florisboard.ime.theme.ThemeExtension
import dev.patrickgold.florisboard.ime.theme.ThemeExtensionComponent
import java.io.File
import java.util.zip.ZipFile
import org.json.JSONObject

/**
 * The few colors of a keyboard theme that the theme picker cards need (window, key, key text, enter key and whether
 * the keys are flat). They are read straight from the theme's stylesheet; whatever cannot be read falls back to
 * colors close to the default day / night themes so that the picker never breaks.
 */
data class UiThemePalette(
    val window: Color,
    val key: Color,
    val keyText: Color,
    val enter: Color,
    val space: Color,
    val flat: Boolean,
)

private val DayFallback = UiThemePalette(
    window = Color(0xFFE0E0E0), key = Color.White, keyText = Color.Black, enter = Color(0xFF4CAF50), space = Color.White, flat = false,
)
private val NightFallback = UiThemePalette(
    window = Color(0xFF212121), key = Color(0xFF424242), keyText = Color.White, enter = Color(0xFF4CAF50), space = Color(0xFF424242), flat = false,
)

fun uiThemePalette(context: Context, ext: ThemeExtension, config: ThemeExtensionComponent): UiThemePalette {
    val fallback = if (config.isNightTheme) NightFallback else DayFallback
    return runCatching {
        val json = readStylesheet(context, ext, config) ?: return fallback
        val root = JSONObject(json)
        val defines = root.optJSONObject("@defines") ?: JSONObject()
        fun resolve(raw: String?, depth: Int = 0): String? {
            if (raw == null) return null
            val v = raw.trim()
            if (v.startsWith("var(") && v.endsWith(")") && depth < 6) {
                return resolve(defines.optString(v.substring(4, v.length - 1).trim(), ""), depth + 1)
            }
            return v
        }
        fun prop(rule: String, name: String): Color? {
            val raw = root.optJSONObject(rule)?.optString(name, "")?.takeIf { it.isNotEmpty() } ?: return null
            return parseColor(resolve(raw), config.isNightTheme)
        }
        val window = prop("window", "background") ?: fallback.window
        val keyBg = prop("key", "background")
        UiThemePalette(
            window = window,
            key = keyBg ?: fallback.key,
            keyText = prop("key", "foreground") ?: fallback.keyText,
            enter = prop("key[code=10]", "background") ?: fallback.enter,
            space = prop("key[code=32]", "background") ?: keyBg ?: fallback.space,
            flat = keyBg == null || keyBg.alpha < 0.05f,
        )
    }.getOrDefault(fallback)
}

private fun readStylesheet(context: Context, ext: ThemeExtension, config: ThemeExtensionComponent): String? {
    val ref = ext.sourceRef ?: return null
    val path = config.stylesheetPath()
    return when {
        ref.isAssets -> context.assets.open(ref.relativePath.removeSuffix("/") + "/" + path).use {
            it.readBytes().toString(Charsets.UTF_8)
        }
        ref.isCache || ref.isInternal -> ZipFile(File(ref.absolutePath(context))).use { zip ->
            val entry = zip.getEntry(path) ?: return null
            zip.getInputStream(entry).use { it.readBytes().toString(Charsets.UTF_8) }
        }
        else -> null
    }
}

private fun parseColor(value: String?, night: Boolean): Color? {
    val v = value?.trim()?.lowercase() ?: return null
    if (v.isEmpty()) return null
    if (v == "transparent") return Color.Transparent
    if (v.startsWith("#")) {
        val h = v.substring(1)
        return when (h.length) {
            3 -> Color(
                red = h.substring(0, 1).repeat(2).toInt(16) / 255f,
                green = h.substring(1, 2).repeat(2).toInt(16) / 255f,
                blue = h.substring(2, 3).repeat(2).toInt(16) / 255f,
            )
            6 -> Color(
                red = h.substring(0, 2).toInt(16) / 255f,
                green = h.substring(2, 4).toInt(16) / 255f,
                blue = h.substring(4, 6).toInt(16) / 255f,
            )
            8 -> Color(
                red = h.substring(0, 2).toInt(16) / 255f,
                green = h.substring(2, 4).toInt(16) / 255f,
                blue = h.substring(4, 6).toInt(16) / 255f,
                alpha = h.substring(6, 8).toInt(16) / 255f,
            )
            else -> null
        }
    }
    if (v.startsWith("rgb")) {
        val nums = v.substringAfter("(").substringBefore(")").split(",", " ").filter { it.isNotBlank() }
        if (nums.size < 3) return null
        val a = if (nums.size >= 4) nums[3].trim().toFloat() else 1f
        return Color(
            red = nums[0].trim().toFloat() / 255f,
            green = nums[1].trim().toFloat() / 255f,
            blue = nums[2].trim().toFloat() / 255f,
            alpha = a,
        )
    }
    if (v.startsWith("dynamic-")) {
        // Material You colors follow the phone's wallpaper; the card shows a typical Material scheme instead.
        val id = v.substringAfter("(").substringBefore(")")
        return if (night) {
            when (id.lowercase()) {
                "background", "surfacedim" -> Color(0xFF1C1B1F)
                "onbackground", "onsurface" -> Color(0xFFE6E1E5)
                "primary", "inverseprimary" -> Color(0xFFD0BCFF)
                "onprimary" -> Color(0xFF381E72)
                "secondary" -> Color(0xFFCCC2DC)
                "secondarycontainer" -> Color(0xFF4A4458)
                else -> Color(0xFF2B2930)
            }
        } else {
            when (id.lowercase()) {
                "background", "surfacebright" -> Color(0xFFFFFBFE)
                "onbackground", "onsurface" -> Color(0xFF1C1B1F)
                "primary", "inverseprimary" -> Color(0xFF6750A4)
                "onprimary" -> Color.White
                "secondary" -> Color(0xFF625B71)
                "secondarycontainer" -> Color(0xFFE8DEF8)
                else -> Color(0xFFECE6F0)
            }
        }
    }
    return null
}
