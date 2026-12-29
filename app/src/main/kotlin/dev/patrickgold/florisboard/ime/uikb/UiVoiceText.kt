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

/**
 * Text handling for the built-in voice typing ([UiVoice]): spoken punctuation / new line commands, the "delete the
 * last phrase" command and the capital letters after a sentence end. Everything works on the phone, on the text the
 * recognizer returns.
 */
internal object UiVoiceText {
    /** Signs that are written without a space before them. */
    const val MARKS = ".,،؟?!؛:"

    private class Command(val words: List<String>, val sign: String)

    // Words are compared in their normalized form (see [norm]). Longer commands first.
    private val commands: List<Command> = listOf(
        Command(listOf("علامه", "استفهام"), "؟"),
        Command(listOf("علامه", "الاستفهام"), "؟"),
        Command(listOf("علامه", "تعجب"), "!"),
        Command(listOf("علامه", "التعجب"), "!"),
        Command(listOf("سطر", "جديد"), "\n"),
        Command(listOf("نقطه"), "."),
        Command(listOf("فاصله"), "،"),
        Command(listOf("question", "mark"), "?"),
        Command(listOf("exclamation", "mark"), "!"),
        Command(listOf("exclamation", "point"), "!"),
        Command(listOf("full", "stop"), "."),
        Command(listOf("new", "line"), "\n"),
        Command(listOf("period"), "."),
        Command(listOf("comma"), ","),
    ).sortedByDescending { it.words.size }

    // A phrase that is only one of these removes the last phrase written by voice.
    private val deleteCommands: List<List<String>> = listOf(
        listOf("امسح"),
        listOf("احذف"),
        listOf("امسح", "الاخيره"),
        listOf("احذف", "الاخيره"),
        listOf("delete", "last"),
        listOf("scratch", "that"),
    )

    /** Lower case, no diacritics / tatweel, alef forms, ta marbuta and alef maqsura unified, no end punctuation. */
    private fun norm(word: String): String {
        val sb = StringBuilder()
        for (c in word.trim()) {
            when {
                c in '\u064B'..'\u065F' || c == '\u0670' || c == '\u0640' -> Unit
                c == 'أ' || c == 'إ' || c == 'آ' || c == 'ٱ' -> sb.append('ا')
                c == 'ة' -> sb.append('ه')
                c == 'ى' -> sb.append('ي')
                else -> sb.append(c.lowercaseChar())
            }
        }
        return sb.toString().trimEnd('.', ',', '!', '?', '،', '؟', '؛', ':')
    }

    private fun words(text: String): List<String> =
        text.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }

    /** True when the whole phrase is a "delete the last phrase" command. */
    fun isDeleteCommand(text: String): Boolean {
        val w = words(text).map { norm(it) }
        return deleteCommands.any { it == w }
    }

    /**
     * True when the (still unfinished) phrase could become a delete command: such a partial result is not written,
     * so the command word never flashes in the field.
     */
    fun isDeletePrefix(text: String): Boolean {
        val w = words(text).map { norm(it) }
        if (w.isEmpty()) return false
        return deleteCommands.any { cmd -> w.size <= cmd.size && cmd.subList(0, w.size) == w }
    }

    /**
     * Replaces spoken signs by the signs: "hello period how are you question mark" -> "hello. how are you?".
     * A sign has no space before it, the next word has one; a new line has none after it.
     */
    fun applyCommands(text: String): String {
        val tokens = words(text)
        val normalized = tokens.map { norm(it) }
        val sb = StringBuilder()
        var i = 0
        while (i < tokens.size) {
            val m = commands.firstOrNull { c ->
                i + c.words.size <= tokens.size && c.words.indices.all { k -> normalized[i + k] == c.words[k] }
            }
            if (m != null) {
                while (sb.isNotEmpty() && sb.last() == ' ') sb.setLength(sb.length - 1)
                sb.append(m.sign)
                i += m.words.size
            } else {
                if (sb.isNotEmpty() && sb.last() != '\n') sb.append(' ')
                sb.append(tokens[i])
                i++
            }
        }
        return sb.toString()
    }

    /** True when the text before the cursor ends a sentence (". " "! " "? " or a new line). */
    fun endsSentence(before: String): Boolean {
        val t = before.trimEnd(' ', '\t')
        return t.isNotEmpty() && (t.last() == '.' || t.last() == '!' || t.last() == '?' || t.last() == '\n')
    }

    /**
     * Capital letter for the first Latin letter of each sentence. [capFirst]: the phrase starts a sentence. A letter
     * after "." is only capitalized when a space follows the sign ("google.com" stays as it is).
     */
    fun capitalize(text: String, capFirst: Boolean): String {
        val sb = StringBuilder(text.length)
        var cap = capFirst
        var pendingEnd = false
        for (c in text) {
            when {
                c == ' ' || c == '\t' -> {
                    if (pendingEnd) {
                        cap = true
                        pendingEnd = false
                    }
                    sb.append(c)
                }
                c == '\n' -> {
                    cap = true
                    pendingEnd = false
                    sb.append(c)
                }
                c == '.' || c == '!' || c == '?' -> {
                    pendingEnd = true
                    sb.append(c)
                }
                c.isLetterOrDigit() -> {
                    if (cap && c in 'a'..'z') sb.append(c.uppercaseChar()) else sb.append(c)
                    cap = false
                    pendingEnd = false
                }
                else -> {
                    pendingEnd = false
                    sb.append(c)
                }
            }
        }
        return sb.toString()
    }
}
