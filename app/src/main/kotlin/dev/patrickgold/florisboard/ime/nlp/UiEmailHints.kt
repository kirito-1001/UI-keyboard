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

package dev.patrickgold.florisboard.ime.nlp

/**
 * Suggestions inside an e-mail or web address: the provider names after the "@" of an e-mail address and the domain
 * endings after the "." of an address. A normal full stop at the end of a sentence gets nothing.
 */
object UiEmailHints {
    enum class Slot { NONE, PROVIDER, ENDING }

    /** True while the edit field is an address field (browser address bar); set by NlpManager before each request. */
    @Volatile
    var uriField: Boolean = false

    private val providers = listOf("gmail", "hotmail")
    private val endings = listOf("com", "net")

    /**
     * What may come next in an address. [before] is the text in front of the cursor WITHOUT the letters of the word
     * that is being typed.
     */
    fun slot(before: CharSequence): Slot {
        val token = before.toString().takeLast(80).takeLastWhile { !it.isWhitespace() }
        if (token.length < 2) return Slot.NONE
        if (token.last() == '@') {
            // Something must stand in front of the "@" (a lone "@name" is a mention, not an address)
            return if (token.dropLast(1).any { it.isLetterOrDigit() }) Slot.PROVIDER else Slot.NONE
        }
        if (token.last() == '.') {
            val lower = token.lowercase()
            val at = lower.indexOf('@')
            if (at > 0) {
                // "name@site." has exactly one dot after the "@", so "name@site.com." gets no suggestion
                val domain = lower.substring(at + 1)
                return if (domain.length >= 2 && domain.first() != '.' && domain.count { it == '.' } == 1) {
                    Slot.ENDING
                } else {
                    Slot.NONE
                }
            }
            if (uriField || lower.startsWith("www.") || lower.contains("://")) {
                val host = lower.substringAfter("://").removePrefix("www.")
                return if (host.length >= 2 && host.first() != '.' && !host.contains('/') &&
                    host.count { it == '.' } == 1
                ) {
                    Slot.ENDING
                } else {
                    Slot.NONE
                }
            }
        }
        return Slot.NONE
    }

    /** The hint words of [slot] which start with [typed] (ignoring case), best first. */
    fun words(slot: Slot, typed: String): List<String> {
        val list = when (slot) {
            Slot.PROVIDER -> providers
            Slot.ENDING -> endings
            Slot.NONE -> return emptyList()
        }
        return list.filter { it.startsWith(typed, ignoreCase = true) }
    }

    /** True when [word] is one of the hint words of the address part that [before] ends with. */
    fun isHint(before: CharSequence, word: String): Boolean {
        return words(slot(before), "").any { it.equals(word, ignoreCase = true) }
    }
}
