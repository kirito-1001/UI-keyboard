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

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.inputmethod.EditorInfo
import dev.patrickgold.florisboard.FlorisImeService
import dev.patrickgold.florisboard.ime.editor.EditorInstance
import dev.patrickgold.florisboard.ime.editor.FlorisEditorInfo

/**
 * Automatic filling of the card fields after the user picked a card number in the cards panel.
 *
 * It only ever starts from that tap (never when a field gets focus). After the number is typed, the keyboard asks the
 * app to go to the next field (IME action "next", which never submits a form) and, when the new field announces what
 * it is (hint / label / name), types the expiry date or the holder name. It stops at the security code field, at
 * password fields, at an unknown field (unless the fallback order is switched on), when the app changes, or after
 * a short timeout. The security code is never stored, so it is always typed by the user.
 */
object UiCardFill {
    private enum class Kind { NUMBER, EXPIRY, NAME, CVV, OTHER, UNKNOWN }

    private const val TIMEOUT_MS = 15_000L
    private const val NEXT_DELAY_MS = 350L
    private const val MAX_STEPS = 4

    private val handler = Handler(Looper.getMainLooper())

    private var packageName: String? = null
    private var expiry: String = ""
    private var holder: String = ""
    private var deadline = 0L
    private var steps = 0
    private var fallback = true
    private var active = false
    /** Incremented whenever a new field starts, so a delayed "next" is skipped if the app already moved on itself. */
    private var fieldSeq = 0
    /** Identity of the field being filled (id + texts), so a restart of the same field is not seen as a new one. */
    private var currentField = ""
    private var nextSent = false

    private fun signature(info: EditorInfo) = "${info.fieldId}|${info.hintText}|${info.label}|${info.fieldName}|${info.inputType}"

    /** Called after the card number was typed into the current field. */
    fun start(info: FlorisEditorInfo, expiry: String, holder: String, fallback: Boolean) {
        cancel()
        val packageName = info.packageName
        currentField = signature(info.base)
        nextSent = false
        if (packageName == null || (expiry.isBlank() && holder.isBlank())) return
        this.packageName = packageName
        this.expiry = expiry
        this.holder = holder
        this.fallback = fallback
        this.deadline = SystemClock.uptimeMillis() + TIMEOUT_MS
        this.steps = 0
        this.active = true
        scheduleNext()
    }

    fun cancel() {
        active = false
        packageName = null
        expiry = ""
        holder = ""
        handler.removeCallbacksAndMessages(null)
    }

    private fun scheduleNext() {
        val seqAtSchedule = fieldSeq
        handler.postDelayed({
            if (!active) return@postDelayed
            if (SystemClock.uptimeMillis() > deadline) { cancel(); return@postDelayed }
            // The app (or site) already moved to the next field by itself: onNewField handled it
            if (fieldSeq != seqAtSchedule) return@postDelayed
            nextSent = true
            FlorisImeService.currentInputConnection()?.performEditorAction(EditorInfo.IME_ACTION_NEXT)
            // If no new field starts at all, give up after the timeout (the handler below does it)
            handler.postDelayed({ if (active && fieldSeq == seqAtSchedule) cancel() }, 1500L)
        }, NEXT_DELAY_MS)
    }

    /** Called by the keyboard service each time an input field starts. */
    fun onNewField(info: FlorisEditorInfo, editor: EditorInstance) {
        if (!active) return
        // A restart of the same field before we asked for the next one: ignore it
        if (!nextSent && signature(info.base) == currentField) return
        currentField = signature(info.base)
        nextSent = false
        fieldSeq++
        if (info.packageName != packageName || SystemClock.uptimeMillis() > deadline || steps >= MAX_STEPS) {
            cancel()
            return
        }
        val base = info.base
        val variation = base.inputType and InputType.TYPE_MASK_VARIATION
        val isPassword = variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
            variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD ||
            (base.inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_NUMBER &&
                variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD)
        if (isPassword) { cancel(); return }

        var kind = classify(base)
        if (kind == Kind.UNKNOWN && fallback) {
            kind = if (expiry.isNotBlank()) Kind.EXPIRY else Kind.NAME
        }
        val value = when (kind) {
            Kind.EXPIRY -> expiry
            Kind.NAME -> holder
            else -> ""
        }
        if (value.isBlank()) { cancel(); return }

        steps++
        // Typed after the keyboard finished starting on this field
        handler.post {
            if (!active) return@post
            UiVault.lastInsertAt = SystemClock.uptimeMillis()
            editor.phantomSpace.setInactive()
            editor.commitText(value)
            if (kind == Kind.EXPIRY) expiry = "" else holder = ""
            if (expiry.isBlank() && holder.isBlank()) {
                cancel()
            } else {
                scheduleNext()
            }
        }
    }

    private fun classify(info: EditorInfo): Kind {
        val text = buildString {
            append(info.hintText ?: "").append(' ')
            append(info.label ?: "").append(' ')
            append(info.fieldName ?: "")
        }.lowercase()
        if (text.isBlank()) return Kind.UNKNOWN
        fun has(vararg words: String) = words.any { text.contains(it) }
        return when {
            has("cvv", "cvc", "cvn", "csc", "security code", "security", "verification", "رمز الأمان", "رمز الامان", "كود الأمان") -> Kind.CVV
            has("expir", "mm/yy", "mm / yy", "mm/aa", "mm-yy", "valid", "exp", "انتهاء", "صلاحية") -> Kind.EXPIRY
            has("name", "holder", "owner", "اسم", "صاحب") -> Kind.NAME
            has("number", "card", "رقم", "بطاقة") -> Kind.NUMBER
            // The field announces something else (e-mail, phone, ZIP...): nothing is typed there
            else -> Kind.OTHER
        }
    }
}
