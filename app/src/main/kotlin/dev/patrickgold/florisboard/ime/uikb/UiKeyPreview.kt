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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import dev.patrickgold.florisboard.ime.keyboard.KeyCustomizations
import dev.patrickgold.florisboard.ime.core.Subtype
import dev.patrickgold.florisboard.ime.keyboard.ComputingEvaluator
import dev.patrickgold.florisboard.ime.keyboard.DefaultComputingEvaluator
import dev.patrickgold.florisboard.ime.keyboard.Keyboard
import dev.patrickgold.florisboard.ime.keyboard.KeyboardState

/**
 * Marks an evaluator which shows every key: the keys removed or merged by the user (Settings > Key customization)
 * are computed as normal visible keys, so the settings preview can show them.
 */
interface ShowsAllKeys

/**
 * The evaluator of the key preview in Settings > Key customization. It is separate from the evaluator of the real
 * keyboard (nothing of the real keyboard is changed), and shows all keys ([ShowsAllKeys]).
 */
class UiPreviewEvaluator(
    override val version: Int,
    override val keyboard: Keyboard,
    override val subtype: Subtype,
    private val appContext: Context,
) : ComputingEvaluator by DefaultComputingEvaluator, ShowsAllKeys {
    override val state: KeyboardState = KeyboardState.new()

    /**
     * The key customizations which are being edited and not saved yet. While set, the preview uses them instead of
     * the saved ones (colors, long-press items, merged letters).
     */
    var customizationsOverride: KeyCustomizations? by mutableStateOf(null)

    override fun context(): Context = appContext
}
