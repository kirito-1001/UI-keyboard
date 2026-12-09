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

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.text.InputType
import android.view.inputmethod.EditorInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.editor.FlorisEditorInfo
import dev.patrickgold.florisboard.ime.keyboard.FlorisImeSizing
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import org.florisboard.lib.snygg.ui.SnyggText

/**
 * Offers to save a login (e-mail / user name + password typed with this keyboard) into the wallet.
 *
 * What is watched: the text of each single-line field while the user types (a snapshot kept in memory only), and
 * which field is a password field. When the user leaves a password field for another field of the same app and a
 * user name and a password were typed before, a bar is shown in the place of the toolbar. The data is kept in memory
 * for at most one minute and is never written anywhere unless the user agrees (and passes the fingerprint check).
 * Never active in incognito mode, in this app itself, or when switched off in the wallet settings.
 *
 * While the site name is being typed, the keyboard's keys are routed into the bar (see [captureText]).
 */
object UiLoginSave {
    enum class Phase { NONE, ASK, NAME, SAVING, UPDATE, DONE }

    var phase by mutableStateOf(Phase.NONE)
        private set

    /** The site name being typed. */
    var site by mutableStateOf("")
        private set

    /** A string resource shown in the bar after saving (saved / already saved / failed). */
    var resultRes by mutableStateOf<Int?>(null)
        private set

    private const val KEEP_MS = 60_000L
    /** While the site name is typed / the answer is waited for. */
    private const val NAME_KEEP_MS = 180_000L

    private val handler = Handler(Looper.getMainLooper())

    // What was watched in the current app
    private var trackPackage: String? = null
    private var trackUser = ""
    private var trackPass = ""
    private var currentIsPassword = false
    private var currentIsPlain = false
    private var currentSig = ""
    /** False in incognito mode, in this app and when the feature is off: nothing is watched then. */
    private var allowed = false

    // The offered login (kept while the bar is shown)
    private var offerPackage: String? = null
    private var offerUser = ""
    private var offerPass = ""
    private var confirmedUpdate = false

    private val expire = Runnable { clearTracking() }
    private val expireOffer = Runnable { cancel() }

    private fun signature(info: EditorInfo) =
        "${info.fieldId}|${info.hintText}|${info.label}|${info.fieldName}|${info.inputType}"

    private fun isPasswordType(inputType: Int): Boolean {
        val cls = inputType and InputType.TYPE_MASK_CLASS
        val variation = inputType and InputType.TYPE_MASK_VARIATION
        return when (cls) {
            InputType.TYPE_CLASS_TEXT ->
                variation == InputType.TYPE_TEXT_VARIATION_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD ||
                    variation == InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD
            InputType.TYPE_CLASS_NUMBER -> variation == InputType.TYPE_NUMBER_VARIATION_PASSWORD
            else -> false
        }
    }

    /** A single-line field a user name can be typed into: text, number or phone (not only e-mail addresses). */
    private fun isUserNameField(inputType: Int): Boolean {
        if (isPasswordType(inputType)) return false
        return when (inputType and InputType.TYPE_MASK_CLASS) {
            InputType.TYPE_CLASS_TEXT -> (inputType and InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0
            InputType.TYPE_CLASS_NUMBER, InputType.TYPE_CLASS_PHONE -> true
            else -> false
        }
    }

    /** Some apps / browsers do not flag a password field: its hint, label or name is checked as well. */
    private fun looksLikePassword(info: EditorInfo): Boolean {
        val text = buildString {
            append(info.hintText ?: "").append(' ')
            append(info.label ?: "").append(' ')
            append(info.fieldName ?: "")
        }.lowercase()
        if (text.isBlank()) return false
        return listOf("password", "passwd", "pwd", "كلمة المرور", "كلمة السر", "كلمه المرور", "كلمه السر")
            .any { text.contains(it) }
    }

    private fun clearTracking() {
        handler.removeCallbacks(expire)
        trackUser = ""
        trackPass = ""
    }

    private fun prefOn(): Boolean = runCatching {
        val prefs by dev.patrickgold.florisboard.app.FlorisPreferenceStore
        prefs.smartbar.uiVaultOfferSave.get()
    }.getOrDefault(false)

    /** Called by the service each time an input field starts. [incognito]: the keyboard is in incognito mode. */
    fun onNewField(context: Context, info: FlorisEditorInfo, incognito: Boolean) {
        val base = info.base
        val sig = signature(base)
        val pkg = info.packageName
        if (pkg != trackPackage) {
            // Another app: forget everything about the old one (and close a bar that belongs to it)
            clearTracking()
            trackPackage = pkg
            currentIsPassword = false
            currentIsPlain = false
            currentSig = ""
            if (phase != Phase.NONE && pkg != offerPackage) cancel()
        }
        allowed = !incognito && prefOn() && pkg != null && pkg != context.packageName
        if (!allowed) {
            // Nothing is watched or kept (a bar that is already open stays until it is answered or expires)
            clearTracking()
            currentSig = sig
            currentIsPassword = false
            currentIsPlain = false
            return
        }
        val leftPassword = currentIsPassword && sig != currentSig
        if (leftPassword) offer(context, pkg, incognito)
        currentSig = sig
        currentIsPassword = isPasswordType(base.inputType) || looksLikePassword(base)
        currentIsPlain = isUserNameField(base.inputType) && !currentIsPassword
    }

    /** Shows the bar if a user name and a password were typed (the bar stays for a minute, even if the keyboard closes). */
    private fun offer(context: Context, pkg: String?, incognito: Boolean) {
        if (phase != Phase.NONE || trackUser.isBlank() || trackPass.isEmpty()) return
        if (incognito || !prefOn() || pkg == null || pkg == context.packageName) return
        // Already saved (same user name and same password)? Then nothing is asked. No fingerprint is needed to compare.
        val saved = UiVault.peekLogins(context)
        if (saved != null && saved.any { it.username.trim().equals(trackUser, ignoreCase = true) && it.password == trackPass }) {
            clearTracking()
            return
        }
        offerPackage = pkg
        offerUser = trackUser
        offerPass = trackPass
        confirmedUpdate = false
        clearTracking()
        handler.removeCallbacks(expireOffer)
        handler.postDelayed(expireOffer, KEEP_MS)
        phase = Phase.ASK
    }

    /** The enter key was pressed (the key still works as usual): inside a password field it means "log in". */
    fun onEnter(context: Context, incognito: Boolean) {
        if (currentIsPassword) offer(context, trackPackage, incognito)
    }

    /** The keyboard closed (for example after tapping a login button): offer now, the bar shows when it opens again. */
    fun onInputFinished(context: Context, incognito: Boolean) {
        if (currentIsPassword) offer(context, trackPackage, incognito)
    }

    /** Called by the service after the text of the current field changed ([text] is the field content). */
    fun onContent(text: String) {
        if (!allowed || phase != Phase.NONE) return
        if (currentIsPassword) {
            trackPass = text
        } else if (currentIsPlain && trackPass.isEmpty() && text.length <= 120) {
            trackUser = text.trim()
        } else {
            return
        }
        handler.removeCallbacks(expire)
        handler.postDelayed(expire, KEEP_MS)
    }

    // ---- Bar actions ----

    fun cancel() {
        handler.removeCallbacks(expireOffer)
        handler.removeCallbacks(hideDone)
        offerUser = ""
        offerPass = ""
        offerPackage = null
        confirmedUpdate = false
        site = ""
        resultRes = null
        phase = Phase.NONE
    }

    /** "Save": next the site name is typed. */
    fun accept(context: Context) {
        if (phase != Phase.ASK) return
        site = defaultName(context, offerPackage)
        phase = Phase.NAME
        restartOfferTimer(NAME_KEEP_MS)
    }

    private fun restartOfferTimer(ms: Long) {
        handler.removeCallbacks(expireOffer)
        handler.postDelayed(expireOffer, ms)
    }

    private fun findExisting(saved: List<VaultLogin>?): VaultLogin? {
        val key = siteKey(site.trim())
        return saved?.firstOrNull {
            it.username.trim().equals(offerUser, ignoreCase = true) && sameSite(siteKey(it.site), key)
        }
    }

    /** "OK" after the site name (or "Update"): asks for the fingerprint, then writes. */
    fun confirm(context: Context) {
        if (phase == Phase.NAME && site.isBlank()) return
        if (phase == Phase.NAME) {
            // Compared without the fingerprint; the fingerprint is only asked when something is really written
            val existing = findExisting(UiVault.peekLogins(context))
            if (existing != null) {
                if (existing.password == offerPass) {
                    finish(R.string.ui__login__exists)
                } else {
                    phase = Phase.UPDATE
                    restartOfferTimer(NAME_KEEP_MS)
                }
                return
            }
        }
        if (phase == Phase.UPDATE) confirmedUpdate = true
        phase = Phase.SAVING
        restartOfferTimer(NAME_KEEP_MS)
        if (UiVault.checkedRecently()) {
            UiVault.unlock(context.applicationContext, "save")
        } else {
            UiVault.launchAuth(context.applicationContext, "save")
        }
    }

    /** Called by [UiVault.unlock] (target "save") while the data is open. Reads and writes the wallet. */
    fun onUnlocked(context: Context) {
        if (phase != Phase.SAVING || offerPass.isEmpty()) return
        if (UiVault.unreadable) {
            finish(R.string.ui__login__failed)
            return
        }
        val name = site.trim()
        val key = siteKey(name)
        val existing = UiVault.data.logins.firstOrNull {
            it.username.trim().equals(offerUser, ignoreCase = true) && sameSite(siteKey(it.site), key)
        }
        try {
            when {
                existing == null -> {
                    UiVault.upsertLogin(
                        context,
                        VaultLogin(id = UiVault.newId(), site = name, username = offerUser, password = offerPass),
                    )
                    finish(R.string.ui__login__saved)
                }
                existing.password == offerPass -> finish(R.string.ui__login__exists)
                !confirmedUpdate -> {
                    handler.removeCallbacks(expireOffer)
                    handler.postDelayed(expireOffer, KEEP_MS)
                    phase = Phase.UPDATE
                }
                else -> {
                    UiVault.upsertLogin(context, existing.copy(password = offerPass))
                    finish(R.string.ui__login__saved)
                }
            }
        } catch (e: Exception) {
            finish(R.string.ui__login__failed)
        }
        showKeyboardSoon()
    }

    private val hideDone = Runnable { cancel() }

    /** The fingerprint check was cancelled or is not possible: back to the question, nothing was written. */
    fun onAuthCancelled() {
        if (phase != Phase.SAVING) return
        phase = if (confirmedUpdate) Phase.UPDATE else Phase.NAME
        showKeyboardSoon()
    }

    /** "https://www.Facebook.com/login" and "facebook" both become "facebook". */
    private fun siteKey(site: String): String {
        var s = site.trim().lowercase()
        s = s.removePrefix("https://").removePrefix("http://").removePrefix("www.").removePrefix("m.")
        s = s.substringBefore('/').substringBefore('.')
        return s.filter { !it.isWhitespace() }
    }

    private fun sameSite(a: String, b: String): Boolean =
        a.isNotEmpty() && b.isNotEmpty() && (a == b || a.startsWith(b) || b.startsWith(a))

    /** After the fingerprint screen the keyboard is hidden: bring it back so the result / question is seen. */
    private fun showKeyboardSoon() {
        for (delay in longArrayOf(250, 900)) {
            handler.postDelayed({
                if (phase != Phase.NONE) {
                    runCatching { dev.patrickgold.florisboard.FlorisImeService.showKeyboard() }
                }
            }, delay)
        }
    }

    private fun finish(res: Int) {
        offerPass = ""
        offerUser = ""
        resultRes = res
        phase = Phase.DONE
        handler.removeCallbacks(expireOffer)
        handler.postDelayed(hideDone, 2000)
    }

    // ---- Keys routed into the site name field ----

    val isNaming: Boolean get() = phase == Phase.NAME

    /** Returns true if the text was taken (the keyboard must not send it to the app). */
    fun captureText(text: String): Boolean {
        if (phase != Phase.NAME) return false
        if (text.contains('\n')) return true
        if (site.length < 60) site += text
        return true
    }

    fun captureDelete(): Boolean {
        if (phase != Phase.NAME) return false
        site = site.dropLast(1)
        return true
    }

    /** The enter key while naming acts as "OK". Returns true if it was taken. */
    fun captureEnter(context: Context): Boolean {
        if (phase != Phase.NAME) return false
        confirm(context)
        return true
    }

    // ---- Site name suggestion ----

    private fun defaultName(context: Context, pkg: String?): String {
        if (pkg == null) return ""
        val pm = context.packageManager
        val label = runCatching { pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString() }.getOrNull()
            ?: return ""
        val isBrowser = runCatching {
            val view = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com")).addCategory(Intent.CATEGORY_BROWSABLE)
            pm.queryIntentActivities(view, PackageManager.MATCH_ALL).any { it.activityInfo.packageName == pkg }
        }.getOrDefault(false)
        // A browser does not tell the address of the page: the user types the name
        return if (isBrowser) "" else label
    }
}

private val BarGreen = Color(0xFF2FB36A)
private val BarGrey = Color(0xFF6B6F73)

/** The bar shown in the place of the toolbar while a login can be saved. */
@Composable
fun UiLoginSaveBar(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val phase = UiLoginSave.phase
    DisposableEffect(Unit) {
        onDispose { if (UiLoginSave.phase == UiLoginSave.Phase.NAME) UiLoginSave.cancel() }
    }
    val pill = RoundedCornerShape(50)
    val question = when (phase) {
        UiLoginSave.Phase.UPDATE -> uiString(R.string.ui__login__update)
        UiLoginSave.Phase.SAVING -> uiString(R.string.ui__login__waiting)
        UiLoginSave.Phase.DONE -> UiLoginSave.resultRes?.let { uiString(it) } ?: ""
        else -> uiString(R.string.ui__login__ask)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(FlorisImeSizing.smartbarHeight)
            .padding(horizontal = 8.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // The question, or the text field for the site name
        if (phase == UiLoginSave.Phase.NAME) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(pill)
                    .background(Color.White)
                    .border(2.dp, BarGreen, pill)
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                // Fixed colors (not the theme's): the field is always white, so the text must always be dark
                val empty = UiLoginSave.site.isEmpty()
                val shown = if (empty) uiString(R.string.ui__login__site_hint) else UiLoginSave.site + "|"
                Text(text = shown, color = if (empty) Color(0xFF888888) else Color(0xFF111111), fontSize = 16.sp, maxLines = 1)
            }
        } else {
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.CenterStart) {
                SnyggText(
                    elementName = FlorisImeUi.SmartbarCandidateWordText.elementName,
                    text = question,
                    modifier = Modifier.padding(horizontal = 8.dp),
                )
            }
        }
        when (phase) {
            UiLoginSave.Phase.ASK -> {
                BarButton(uiString(R.string.ui__login__save), BarGreen, 68.dp) { UiLoginSave.accept(context) }
                BarButton(uiString(R.string.ui__login__no), BarGrey, 52.dp) { UiLoginSave.cancel() }
            }
            UiLoginSave.Phase.NAME -> {
                BarButton(uiString(R.string.ui__login__ok), BarGreen, 74.dp) { UiLoginSave.confirm(context) }
                BarButton(uiString(R.string.ui__login__no), BarGrey, 52.dp) { UiLoginSave.cancel() }
            }
            UiLoginSave.Phase.UPDATE -> {
                BarButton(uiString(R.string.ui__login__update_btn), BarGreen, 74.dp) { UiLoginSave.confirm(context) }
                BarButton(uiString(R.string.ui__login__no), BarGrey, 52.dp) { UiLoginSave.cancel() }
            }
            UiLoginSave.Phase.SAVING -> {
                BarButton(uiString(R.string.ui__login__no), BarGrey, 52.dp) { UiLoginSave.cancel() }
            }
            else -> Unit
        }
    }
}

@Composable
private fun BarButton(text: String, color: Color, width: androidx.compose.ui.unit.Dp, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(50))
            .background(color)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        // White text on the colored button, whatever the theme is
        Text(text = text, color = Color.White, fontSize = 16.sp, maxLines = 1)
    }
}
