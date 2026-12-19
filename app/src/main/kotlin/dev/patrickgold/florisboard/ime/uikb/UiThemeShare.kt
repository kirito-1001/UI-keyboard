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

package dev.patrickgold.florisboard.ime.uikb

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.security.MessageDigest
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream
import org.json.JSONObject

/**
 * Sharing a custom theme as one small file (`.uikbtheme`, a zip with `uikb_theme.json` and one picture per slot) and
 * receiving it on another phone. The file holds only the theme pictures, the letter color and the name: nothing
 * personal. Importing only ever ADDS a new theme; it never replaces or deletes a saved one.
 */
object UiThemeShare {
    const val MimeType = "application/vnd.uikeyboard.theme+zip"
    private const val Marker = "uikb_theme.json"
    private const val Format = "uikb-theme"
    private const val MaxEntryBytes = 6 * 1024 * 1024
    private const val MaxTotalBytes = 30 * 1024 * 1024
    private const val MaxEntries = 40
    private const val MaxSide = 4096

    /** Longest side kept for a received picture (the editor saves at most 1600 px wide backgrounds and about 1100 px tall key pictures). */
    private const val BackgroundSide = 1600
    private const val OtherSide = 1200

    /** [alreadyHad] = a saved theme with exactly the same pictures and letter color existed, so nothing was added. */
    class Imported(val theme: UiCustomTheme, val alreadyHad: Boolean)

    /** Writes [theme] into a file in the cache folder for the share sheet. Returns null if it cannot be shared. */
    fun export(context: Context, theme: UiCustomTheme): File? = runCatching {
        val dir = File(context.cacheDir, "ui_shared").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val label = theme.name.trim().replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_').take(40).ifBlank { "theme" }
        val file = File(dir, "$label.uikbtheme")
        if (writeTo(theme, file)) file else null
    }.getOrNull()

    /** Writes [theme] as a theme file to [file] (used by the share button and by the backup). False if it has no pictures. */
    fun writeTo(theme: UiCustomTheme, file: File): Boolean = runCatching {
        val present = UiCustomSlot.values().filter { slot -> theme.images[slot]?.let { File(it).isFile } == true }
        if (present.isEmpty()) return@runCatching false
        val images = JSONObject()
        present.forEach { images.put(it.name, "${it.name}.jpg") }
        val meta = JSONObject()
            .put("format", Format)
            .put("version", 1)
            .put("name", theme.name.trim())
            .put("light", theme.lightText)
            .put("images", images)
        ZipOutputStream(file.outputStream().buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(Marker))
            zip.write(meta.toString().toByteArray(Charsets.UTF_8))
            zip.closeEntry()
            present.forEach { slot ->
                zip.putNextEntry(ZipEntry("${slot.name}.jpg"))
                File(theme.images.getValue(slot)).inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
        true
    }.getOrDefault(false)

    /** True if the file behind [uri] is a shared theme (a zip that holds the theme marker). Call it off the main thread. */
    fun isThemeFile(context: Context, uri: Uri): Boolean = runCatching {
        context.contentResolver.openInputStream(uri)?.use { raw ->
            ZipInputStream(raw.buffered()).use { zip ->
                var count = 0
                var entry = zip.nextEntry
                while (entry != null && count < MaxEntries) {
                    if (entry.name == Marker) return@runCatching true
                    count++
                    entry = zip.nextEntry
                }
                false
            }
        } ?: false
    }.getOrDefault(false)

    /** Adds the theme in the file behind [uri] to the saved themes. Returns null if the file is not a valid theme. */
    fun import(context: Context, uri: Uri): Imported? = runCatching {
        UiCustomThemes.ensureLoaded(context)
        var meta: JSONObject? = null
        val blobs = mutableMapOf<String, ByteArray>()
        var total = 0
        val opened = context.contentResolver.openInputStream(uri) ?: return@runCatching null
        opened.use { raw ->
            ZipInputStream(raw.buffered()).use { zip ->
                var count = 0
                var entry = zip.nextEntry
                while (entry != null) {
                    count++
                    if (count > MaxEntries) return@runCatching null
                    if (!entry.isDirectory) {
                        val bytes = readCapped(zip, MaxEntryBytes) ?: return@runCatching null
                        total += bytes.size
                        if (total > MaxTotalBytes) return@runCatching null
                        if (entry.name == Marker) {
                            meta = JSONObject(String(bytes, Charsets.UTF_8))
                        } else {
                            blobs[entry.name] = bytes
                        }
                    }
                    entry = zip.nextEntry
                }
            }
        }
        val info = meta ?: return@runCatching null
        if (info.optString("format") != Format || info.optInt("version", 0) != 1) return@runCatching null
        val light = info.optBoolean("light", true)
        val name = info.optString("name", "").filter { !it.isISOControl() }.trim().take(40)

        // Only the known picture names are read, and every picture must really decode.
        val pictures = mutableMapOf<UiCustomSlot, ByteArray>()
        for (slot in UiCustomSlot.values()) {
            val bytes = blobs["${slot.name}.jpg"] ?: continue
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            if (bounds.outWidth > MaxSide || bounds.outHeight > MaxSide) return@runCatching null
            pictures[slot] = bytes
        }
        if (pictures.isEmpty()) return@runCatching null

        // The same theme again: do not add a copy.
        val fingerprint = fingerprint(light, pictures)
        for (saved in UiCustomThemes.themes.value) {
            val savedBytes = mutableMapOf<UiCustomSlot, ByteArray>()
            saved.images.forEach { (slot, path) ->
                runCatching { File(path).readBytes() }.getOrNull()?.let { savedBytes[slot] = it }
            }
            if (saved.lightText == light && fingerprint(saved.lightText, savedBytes) == fingerprint) {
                return@runCatching Imported(saved, true)
            }
        }

        var id = UiCustomThemes.newId()
        while (UiCustomThemes.find(id) != null) id += "1"
        val paths = pictures.mapValues { (slot, bytes) ->
            val limit = if (slot == UiCustomSlot.BACKGROUND) BackgroundSide else OtherSide
            UiCustomThemes.storeImageBytes(context, shrunk(bytes, limit), id, slot)
        }
        val theme = UiCustomTheme(id, paths, light, name)
        UiCustomThemes.save(context, theme)
        Imported(theme, false)
    }.getOrNull()

    /**
     * A received picture longer than [limit] pixels is shrunk: a shared theme may hold pictures up to 4096 px and the
     * keyboard decodes every picture of the active theme at full size, which would use a lot of memory. Pictures that
     * are small enough (every picture the editor saves, so a theme shared by this app) are stored unchanged.
     */
    private fun shrunk(bytes: ByteArray, limit: Int): ByteArray {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val longest = maxOf(bounds.outWidth, bounds.outHeight)
        if (longest <= limit) return bytes
        var sample = 1
        while (longest / (sample * 2) >= limit) sample *= 2
        val options = BitmapFactory.Options().apply { inSampleSize = sample }
        val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options) ?: return bytes
        val scale = limit.toFloat() / maxOf(decoded.width, decoded.height)
        val bitmap = if (scale < 1f) {
            Bitmap.createScaledBitmap(
                decoded,
                (decoded.width * scale).toInt().coerceAtLeast(1),
                (decoded.height * scale).toInt().coerceAtLeast(1),
                true,
            )
        } else {
            decoded
        }
        if (bitmap !== decoded) decoded.recycle()
        val out = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
        bitmap.recycle()
        return out.toByteArray()
    }

    private fun fingerprint(light: Boolean, images: Map<UiCustomSlot, ByteArray>): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update((if (light) 1 else 0).toByte())
        UiCustomSlot.values().forEach { slot ->
            images[slot]?.let {
                digest.update(slot.name.toByteArray(Charsets.UTF_8))
                digest.update(it)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Reads at most [cap] bytes; null if the stream is longer than that. */
    private fun readCapped(input: InputStream, cap: Int): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(8192)
        var total = 0
        while (true) {
            val n = input.read(buffer)
            if (n < 0) break
            total += n
            if (total > cap) return null
            out.write(buffer, 0, n)
        }
        return out.toByteArray()
    }
}
