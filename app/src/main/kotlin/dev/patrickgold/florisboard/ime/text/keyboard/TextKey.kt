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

package dev.patrickgold.florisboard.ime.text.keyboard

import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.keyboard.AbstractKeyData
import dev.patrickgold.florisboard.ime.keyboard.ComputingEvaluator
import dev.patrickgold.florisboard.ime.keyboard.Key
import dev.patrickgold.florisboard.ime.keyboard.KeyData
import dev.patrickgold.florisboard.ime.keyboard.KeyCustomizations
import dev.patrickgold.florisboard.ime.keyboard.normalizeKeyCode
import dev.patrickgold.florisboard.ime.keyboard.KeyboardMode
import dev.patrickgold.florisboard.ime.keyboard.computeImageVector
import dev.patrickgold.florisboard.ime.keyboard.computeLabel
import dev.patrickgold.florisboard.ime.popup.MutablePopupSet
import dev.patrickgold.florisboard.ime.popup.PopupMapping
import dev.patrickgold.florisboard.ime.popup.PopupSet
import dev.patrickgold.florisboard.ime.text.key.KeyCode
import dev.patrickgold.florisboard.ime.text.key.KeyType
import dev.patrickgold.florisboard.ime.text.key.KeyVariation
import dev.patrickgold.florisboard.lib.lowercase

class TextKey(override val data: AbstractKeyData) : Key(data) {
    var computedData: KeyData = TextKeyData.UNSPECIFIED
        private set
    val computedPopups: MutablePopupSet<KeyData> = MutablePopupSet()
    var computedSymbolHint: KeyData? = null
    var computedNumberHint: KeyData? = null
    var computedHintData: KeyData = TextKeyData.UNSPECIFIED

    /** True on the period key of the characters layout: it shows the cards icon as a hint and has the cards shortcut as a long-press key. */
    var vaultHint: Boolean = false

    // This should exclusively be set and used by the TextKeyboardLayout
    var computedDataOnDown: KeyData = TextKeyData.UNSPECIFIED

    /**
     * @param asMergeSource True when this key is only computed to read its letter and its long-press keys, because it
     * was merged into another key by the user (it is not hidden then and it does not take merged keys itself).
     * @param popupEdits False to leave out the long-press items which the user removed or added (the key editor
     * needs the original menu to show what can be moved).
     */
    fun compute(evaluator: ComputingEvaluator, asMergeSource: Boolean = false, popupEdits: Boolean = true) {
        val keyboard = evaluator.keyboard as? TextKeyboard ?: return
        val keyboardMode = keyboard.mode
        // The comma key of the bottom row becomes the suggestions on/off key (the comma moves to the period key)
        val computed = data.compute(evaluator).let {
            if (keyboardMode == KeyboardMode.CHARACTERS && it != null && it.type == KeyType.CHARACTER &&
                it.groupId == KeyData.GROUP_LEFT && it.code != 64 /* @ */ && it.code != 47 /* / */
            ) TextKeyData.SUGGESTIONS_TOGGLE else it
        }
        val prefs by FlorisPreferenceStore
        val hiddenByUser = computed != null && keyboardMode == KeyboardMode.CHARACTERS && !asMergeSource &&
            evaluator !is dev.patrickgold.florisboard.ime.uikb.ShowsAllKeys &&
            (customizationsOf(evaluator).isHidden(computed.code) ||
                isMergedAway(computed.code, customizationsOf(evaluator), keyboard, evaluator))

        if (computed == null || hiddenByUser || !evaluator.evaluateVisible(computed)) {
            computedData = TextKeyData.UNSPECIFIED
            computedPopups.clear()
            isEnabled = false
            isVisible = false

            flayShrink = 0.0f
            flayGrow = 0.0f
            flayWidthFactor = 0.0f
        } else {
            computedData = computed
            computedPopups.clear()
            vaultHint = false
            mergePopups(computed, evaluator, computedPopups::merge)
            if (keyboardMode == KeyboardMode.CHARACTERS || keyboardMode == KeyboardMode.NUMERIC_ADVANCED ||
                keyboardMode == KeyboardMode.SYMBOLS || keyboardMode == KeyboardMode.SYMBOLS2) {
                val computedLabel = computed.label.lowercase(evaluator.subtype.primaryLocale)
                val extLabel = when (computed.groupId) {
                    KeyData.GROUP_ENTER -> {
                        "~enter"
                    }
                    KeyData.GROUP_LEFT -> {
                        "~left"
                    }
                    KeyData.GROUP_RIGHT -> {
                        "~right"
                    }
                    KeyData.GROUP_KANA -> {
                        "~kana"
                    }
                    else -> {
                        computedLabel
                    }
                }
                val extendedPopupsDefault = keyboard.extendedPopupMappingDefault
                val extendedPopups = keyboard.extendedPopupMapping
                var popupSet: PopupSet<AbstractKeyData>? = null
                val kv = evaluator.state.keyVariation
                if (popupSet == null && kv == KeyVariation.PASSWORD) {
                    popupSet = extendedPopups?.get(KeyVariation.PASSWORD)?.get(extLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.PASSWORD)?.get(extLabel)
                }
                if (popupSet == null && (kv == KeyVariation.NORMAL || kv == KeyVariation.PASSWORD)) {
                    popupSet = extendedPopups?.get(KeyVariation.NORMAL)?.get(extLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.NORMAL)?.get(extLabel)
                }
                if (popupSet == null && kv == KeyVariation.EMAIL_ADDRESS) {
                    popupSet = extendedPopups?.get(KeyVariation.EMAIL_ADDRESS)?.get(extLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.EMAIL_ADDRESS)?.get(extLabel)
                }
                if (popupSet == null && (kv == KeyVariation.EMAIL_ADDRESS || kv == KeyVariation.URI)) {
                    popupSet = extendedPopups?.get(KeyVariation.URI)?.get(extLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.URI)?.get(extLabel)
                }
                if (popupSet == null) {
                    popupSet = extendedPopups?.get(KeyVariation.ALL)?.get(extLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.ALL)?.get(extLabel)
                }
                var keySpecificPopupSet: PopupSet<AbstractKeyData>? = null
                if (extLabel != computedLabel) {
                    keySpecificPopupSet = extendedPopups?.get(KeyVariation.ALL)?.get(computedLabel) ?:
                        extendedPopupsDefault?.get(KeyVariation.ALL)?.get(computedLabel)
                }
                computedPopups.apply {
                    keySpecificPopupSet?.let { merge(it, evaluator) }
                    popupSet?.let { merge(it, evaluator) }
                }
                if (computed.code == KeyCode.SUGGESTIONS_TOGGLE) {
                    computedPopups.clear()
                } else if (keyboardMode == KeyboardMode.CHARACTERS && computed.code == 46 &&
                    computed.groupId == KeyData.GROUP_RIGHT) {
                    // The comma (of this language) lives on the period key as a long-press character
                    val commaData = keyboard.keys().asSequence()
                        .filterIsInstance<TextKey>()
                        .mapNotNull { it.data.compute(evaluator) }
                        .firstOrNull { it.groupId == KeyData.GROUP_LEFT }
                        ?.takeIf { it.code != 64 && it.code != 47 && it.type == KeyType.CHARACTER }
                    val commas = listOfNotNull(
                        commaData,
                        TextKeyData(type = KeyType.CHARACTER, code = 44, label = ",").takeIf { commaData?.code != 44 },
                    )
                    for (comma in commas.reversed()) {
                        val has = computedPopups.main?.code == comma.code || computedPopups.relevant.any { it.code == comma.code }
                        if (has) continue
                        if (computedPopups.main == null) computedPopups.main = comma else computedPopups.relevant.add(0, comma)
                    }
                    // The cards shortcut is the main (closest) long-press key of the period key in every language.
                    // It takes the place of the question mark; the previous main key moves next to it.
                    val vault = TextKeyData.VAULT
                    val isQuestionMark = { code: Int? -> code == 63 || code == 1567 }
                    val oldMain = computedPopups.main
                    computedPopups.relevant.removeAll { it.code == vault.code || isQuestionMark(it.code) }
                    if (oldMain != null && oldMain.code != vault.code && !isQuestionMark(oldMain.code)) {
                        computedPopups.relevant.add(0, oldMain)
                    }
                    computedPopups.main = vault
                    vaultHint = true
                }
                if (computed.type == KeyType.CHARACTER) {
                    addComputedHints(computed.code, evaluator, extendedPopups, extendedPopupsDefault)
                }
                if (!asMergeSource && keyboardMode == KeyboardMode.CHARACTERS && computed.type == KeyType.CHARACTER) {
                    addMergedKeys(computed.code, keyboard, evaluator)
                }
                if (popupEdits && keyboardMode == KeyboardMode.CHARACTERS && computed.type == KeyType.CHARACTER) {
                    applyPopupEdits(computed.code, evaluator)
                }
            }
            isEnabled = evaluator.evaluateEnabled(computed)
            isVisible = true

            flayShrink = when (keyboardMode) {
                KeyboardMode.NUMERIC,
                KeyboardMode.NUMERIC_ADVANCED,
                KeyboardMode.PHONE,
                KeyboardMode.PHONE2 -> 1.0f
                else -> when (computed.code) {
                    KeyCode.SHIFT,
                    KeyCode.DELETE -> 1.5f
                    KeyCode.VIEW_CHARACTERS,
                    KeyCode.VIEW_SYMBOLS,
                    KeyCode.VIEW_SYMBOLS2,
                    KeyCode.ENTER -> 0.0f
                    else -> 1.0f
                }
            }
            flayGrow = when (keyboardMode) {
                KeyboardMode.NUMERIC,
                KeyboardMode.PHONE,
                KeyboardMode.PHONE2 -> 0.0f
                KeyboardMode.NUMERIC_ADVANCED -> when (computed.type) {
                    KeyType.NUMERIC -> 1.0f
                    else -> 0.0f
                }
                else -> when (computed.code) {
                    KeyCode.SPACE, KeyCode.CJK_SPACE -> 1.0f
                    else -> 0.0f
                }
            }
            flayWidthFactor = when (keyboardMode) {
                KeyboardMode.NUMERIC,
                KeyboardMode.PHONE,
                KeyboardMode.PHONE2 -> 2.68f
                KeyboardMode.NUMERIC_ADVANCED -> when (computed.code) {
                    44, 46 -> 1.00f
                    KeyCode.VIEW_SYMBOLS, 61 -> 1.26f
                    else -> 1.56f
                }
                else -> when (computed.code) {
                    KeyCode.SHIFT,
                    KeyCode.DELETE -> 1.56f
                    KeyCode.VIEW_CHARACTERS,
                    KeyCode.VIEW_SYMBOLS,
                    KeyCode.VIEW_SYMBOLS2,
                    KeyCode.ENTER -> 1.56f
                    else -> 1.00f
                }
            }
        }
    }

    inline fun setPressed(state: Boolean, blockIfChanged: () -> Unit) {
        if (isPressed != state) {
            isPressed = state
            blockIfChanged()
        }
    }

    /** True if the key [code] was merged by the user into another key which exists on this keyboard. */
    private fun isMergedAway(
        code: Int,
        customizations: KeyCustomizations,
        keyboard: TextKeyboard,
        evaluator: ComputingEvaluator,
    ): Boolean {
        val target = customizations.find(code)?.mergeInto ?: return false
        // No chains: a key which is itself merged away or removed can not take other keys
        if (customizations.find(target)?.mergeInto != null || customizations.isHidden(target)) return false
        return keyboard.keys().asSequence().any { key ->
            val data = key.data.compute(evaluator)
            data != null && data.type == KeyType.CHARACTER && normalizeKeyCode(data.code) == target
        }
    }

    /**
     * Adds the keys which the user merged into this key to its long-press keys: the merged letter is the main
     * long-press key, followed by its own long-press keys and symbols, then the former keys of this key.
     */
    private fun addMergedKeys(keyCode: Int, keyboard: TextKeyboard, evaluator: ComputingEvaluator) {
        val sources = customizationsOf(evaluator).mergedInto(keyCode)
        if (sources.isEmpty()) return
        val letters = ArrayList<KeyData>()
        val extras = ArrayList<KeyData>()
        for (sourceCode in sources) {
            val sourceKey = keyboard.keys().asSequence().firstOrNull { key ->
                val data = key.data.compute(evaluator)
                data != null && data.type == KeyType.CHARACTER && normalizeKeyCode(data.code) == sourceCode
            } ?: continue
            val temp = TextKey(sourceKey.data)
            temp.computedSymbolHint = sourceKey.computedSymbolHint
            temp.computedNumberHint = sourceKey.computedNumberHint
            temp.compute(evaluator, asMergeSource = true)
            val letter = temp.computedData
            if (letter.code == KeyCode.UNSPECIFIED) continue
            letters.add(letter)
            temp.computedPopups.main?.let { extras.add(it) }
            extras.addAll(temp.computedPopups.relevant)
            temp.computedPopups.symbolHint?.let { extras.add(it) }
            temp.computedPopups.numberHint?.let { extras.add(it) }
        }
        if (letters.isEmpty()) return
        val oldMain = computedPopups.main
        val oldRelevant = ArrayList(computedPopups.relevant)
        val result = ArrayList<KeyData>()
        val others = letters.drop(1) + extras + listOfNotNull(oldMain) + oldRelevant
        for (data in others) {
            if (data.code != letters[0].code && data.code != keyCode && result.none { it.code == data.code }) {
                result.add(data)
            }
        }
        computedPopups.main = letters[0]
        computedPopups.relevant.clear()
        computedPopups.relevant.addAll(result)
    }

    /** The key customizations to use: the unsaved ones of the settings preview, otherwise the saved ones. */
    private fun customizationsOf(evaluator: ComputingEvaluator): KeyCustomizations {
        (evaluator as? dev.patrickgold.florisboard.ime.uikb.UiPreviewEvaluator)?.customizationsOverride?.let { return it }
        val prefs by FlorisPreferenceStore
        return prefs.keyboard.keyCustomizations.get()
    }

    /**
     * Applies the long-press items which the user took out of this key or put into it (Settings > Key customization).
     * Removed items disappear from the menu (also a hint), added items follow the other ones.
     */
    private fun applyPopupEdits(keyCode: Int, evaluator: ComputingEvaluator) {
        val custom = customizationsOf(evaluator).find(keyCode) ?: return
        if (custom.removedPopups.isEmpty() && custom.addedPopups.isEmpty()) return
        val removed = custom.removedPopups.toSet()
        if (removed.isNotEmpty()) {
            if (computedPopups.main?.let { it.code in removed } == true) computedPopups.main = null
            computedPopups.relevant.removeAll { it.code in removed }
            if (computedPopups.symbolHint?.let { it.code in removed } == true) computedPopups.symbolHint = null
            if (computedPopups.numberHint?.let { it.code in removed } == true) computedPopups.numberHint = null
        }
        for (item in custom.addedPopups) {
            val exists = computedPopups.main?.code == item.code ||
                computedPopups.symbolHint?.code == item.code ||
                computedPopups.numberHint?.code == item.code ||
                computedPopups.relevant.any { it.code == item.code }
            if (exists) continue
            val data = TextKeyData(type = KeyType.CHARACTER, code = item.code, label = item.label).compute(evaluator)
                ?: continue
            computedPopups.relevant.add(data)
        }
    }

    private fun addComputedHints(
        keyCode: Int,
        evaluator: ComputingEvaluator,
        extendedPopups: PopupMapping?,
        extendedPopupsDefault: PopupMapping?
    ) {
        val symbolHint = computedSymbolHint
        if (symbolHint != null) {
            val evaluatedSymbolHint = symbolHint.compute(evaluator)
            if (symbolHint.code != keyCode) {
                computedPopups.symbolHint = evaluatedSymbolHint
                mergePopups(evaluatedSymbolHint, evaluator, computedPopups::mergeSymbolHint)
                val hintSpecificPopupSet =
                    extendedPopups?.get(KeyVariation.ALL)?.get(symbolHint.label) ?: extendedPopupsDefault?.get(
                        KeyVariation.ALL
                    )?.get(symbolHint.label)
                hintSpecificPopupSet?.let { computedPopups.mergeSymbolHint(it, evaluator) }
            }
        }
        val numericHint = computedNumberHint
        if (numericHint != null) {
            val evaluatedNumberHint = numericHint.compute(evaluator)
            if (numericHint.code != keyCode) {
                computedPopups.numberHint = evaluatedNumberHint
                mergePopups(evaluatedNumberHint, evaluator, computedPopups::mergeNumberHint)
                // The Arabic digit of this key is shown as a normal secondary popup key next to the other ones
                numericHint.popup?.relevant?.forEach { extra ->
                    val extraData = extra.compute(evaluator)
                    if (extraData != null && computedPopups.relevant.none { it.code == extraData.code }) {
                        computedPopups.relevant.add(extraData)
                    }
                }
                val hintSpecificPopupSet =
                    extendedPopups?.get(KeyVariation.ALL)?.get(numericHint.label) ?: extendedPopupsDefault?.get(
                        KeyVariation.ALL
                    )?.get(numericHint.label)
                hintSpecificPopupSet?.let { computedPopups.mergeNumberHint(it, evaluator) }
            }
        }
    }

    private fun mergePopups(
        keyData: KeyData?,
        evaluator: ComputingEvaluator,
        merge: (popups: PopupSet<AbstractKeyData>, evaluator: ComputingEvaluator) -> Unit,
    ) {
        if (keyData?.popup != null) {
            merge(keyData.popup!!, evaluator)
        }
    }

    /**
     * Computes the label, hintedLabel and iconResId for [computedData] based on given [evaluator].
     */
    fun computeLabelsAndDrawables(evaluator: ComputingEvaluator) {
        label = evaluator.computeLabel(computedData)
        hintedLabel = null
        foregroundImageVector = evaluator.computeImageVector(computedData)

        val data = computedData
        if (data.type == KeyType.NUMERIC && evaluator.keyboard.mode == KeyboardMode.PHONE) {
            hintedLabel = when (data.code) {
                48 /* 0 */ -> "+"
                49 /* 1 */ -> ""
                50 /* 2 */ -> "ABC"
                51 /* 3 */ -> "DEF"
                52 /* 4 */ -> "GHI"
                53 /* 5 */ -> "JKL"
                54 /* 6 */ -> "MNO"
                55 /* 7 */ -> "PQRS"
                56 /* 8 */ -> "TUV"
                57 /* 9 */ -> "WXYZ"
                else -> null
            }
        } else if (!data.isSpaceKey() || data.type == KeyType.NUMERIC) {
            val prefs by FlorisPreferenceStore
            computedPopups.getPopupKeys(prefs.keyboard.keyHintConfiguration()).hint.let { hintData ->
                if (hintData?.isSpaceKey() == false) {
                    hintedLabel = hintData.asString(isForDisplay = true)
                    computedHintData = hintData
                } else {
                    hintedLabel = null
                    computedHintData = TextKeyData.UNSPECIFIED
                }
            }
        }
    }

    override fun toString(): String {
        return computedData.toString()
    }
}
