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

package dev.patrickgold.florisboard.app.settings.keyboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import dev.patrickgold.florisboard.app.settings.theme.ProvideKeyboardFont
import dev.patrickgold.florisboard.ime.keyboard.KeyCustomizations
import dev.patrickgold.florisboard.ime.keyboard.ProvideKeyboardRowBaseHeight
import dev.patrickgold.florisboard.ime.text.keyboard.TextKey
import dev.patrickgold.florisboard.ime.text.keyboard.TextKeyboardLayout
import dev.patrickgold.florisboard.ime.theme.FlorisImeTheme
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import dev.patrickgold.florisboard.ime.uikb.UiPreviewEvaluator
import dev.patrickgold.florisboard.ime.uikb.UiThemeBackgroundImage
import org.florisboard.lib.snygg.ui.SnyggBox
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.keyboard.KeyCustomization
import dev.patrickgold.florisboard.ime.keyboard.KeyData
import dev.patrickgold.florisboard.ime.keyboard.KeyboardMode
import dev.patrickgold.florisboard.ime.keyboard.normalizeKeyCode
import dev.patrickgold.florisboard.ime.text.key.KeyCode
import dev.patrickgold.florisboard.ime.text.key.KeyType
import dev.patrickgold.florisboard.keyboardManager
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.florisboard.subtypeManager
import dev.patrickgold.jetpref.datastore.model.observeAsState
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes

/** A key which can be customized: its normalized code and the label shown in the editor. */
private data class EditableKey(val code: Int, val label: String, val isLetter: Boolean = false)

/** The keyboard shown in the preview: the real keys (all of them, also removed and merged ones) with their editable data. */
private class PreviewState(
    val evaluator: UiPreviewEvaluator,
    val keys: List<Pair<TextKey, EditableKey>>,
)

private fun friendlyLabel(code: Int, label: String): String = when (code) {
    KeyCode.SHIFT -> "⇧"
    KeyCode.DELETE -> "⌫"
    KeyCode.ENTER -> "⏎"
    KeyCode.SPACE -> "␣"
    KeyCode.LANGUAGE_SWITCH -> "🌐"
    KeyCode.VIEW_SYMBOLS -> "?123"
    KeyCode.VIEW_CHARACTERS -> "ABC"
    KeyCode.VIEW_SYMBOLS2 -> "=\\<"
    KeyCode.IME_UI_MODE_MEDIA -> "☺"
    else -> label.ifBlank { "#$code" }
}

private val ColorPresets: List<Int> = listOf(
    0xFF43D17A.toInt(), 0xFFFFFFFF.toInt(), 0xFF000000.toInt(), 0xFFB0BEC5.toInt(), 0xFF455A64.toInt(),
    0xFFE53935.toInt(), 0xFFFB8C00.toInt(), 0xFFFDD835.toInt(), 0xFF43A047.toInt(),
    0xFF00ACC1.toInt(), 0xFF1E88E5.toInt(), 0xFF5E35B1.toInt(), 0xFFD81B60.toInt(),
)

/**
 * Settings screen which lets the user remove keys, merge a letter into the long-press menu of another key and change
 * the colors of keys.
 */
@Composable
fun KeyCustomizationScreen() = FlorisScreen {
    title = stringRes(R.string.settings__key_customization__title)
    // The preview at the top is the real keyboard drawing, so the typing test field is not needed here
    previewFieldVisible = false
    scrollable = false

    val context = LocalContext.current
    val keyboardManager by context.keyboardManager()
    val subtypeManager by context.subtypeManager()
    val store by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val customizations by store.keyboard.keyCustomizations.observeAsState()
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()

    var preview by remember { mutableStateOf<PreviewState?>(null) }
    var selected by remember { mutableStateOf<EditableKey?>(null) }
    // True while the user picks the key which should get the long-press letter of the selected key
    var mergeMode by remember { mutableStateOf(false) }
    var mergeMessage by remember { mutableStateOf<String?>(null) }

    // Built once per language (not on every change: key colors and the removed / merged marks are read live), and on a
    // background thread, so opening the screen stays smooth
    LaunchedEffect(activeSubtype) {
        val appContext = context.applicationContext
        val built = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
            val keyboard = keyboardManager.layoutManager
                .computeKeyboardAsync(KeyboardMode.CHARACTERS, activeSubtype).await()
            // A separate evaluator which shows every key (also the removed and merged ones); the real keyboard is untouched
            val evaluator = UiPreviewEvaluator(
                version = System.nanoTime().toInt(),
                keyboard = keyboard,
                subtype = activeSubtype,
                appContext = appContext,
            )
            for (key in keyboard.keys()) {
                key.compute(evaluator)
                key.computeLabelsAndDrawables(evaluator)
            }
            val list = ArrayList<Pair<TextKey, EditableKey>>()
            for (row in keyboard.arrangement) {
                for (key in row) {
                    // The computed data is what the real keyboard uses (for example the comma key is the suggestions key)
                    val data: KeyData = key.computedData
                    if (data.code != KeyCode.UNSPECIFIED) {
                        list += key to EditableKey(
                            code = normalizeKeyCode(data.code),
                            label = friendlyLabel(data.code, key.label ?: data.label),
                            isLetter = data.type == KeyType.CHARACTER && data.code > 0 &&
                                Character.isLetter(data.code),
                        )
                    }
                }
            }
            PreviewState(evaluator, list)
        }
        preview = built
    }

    fun update(code: Int, transform: (KeyCustomization) -> KeyCustomization) {
        scope.launch { store.keyboard.keyCustomizations.set(customizations.update(code, transform)) }
    }

    val errorSelf = stringRes(R.string.ui__key_merge__error_self)
    val errorNotLetter = stringRes(R.string.ui__key_merge__error_not_letter)
    val errorTargetMerged = stringRes(R.string.ui__key_merge__error_target_merged)

    // A tap on a key of the preview: select it for editing, or (while merging) choose the key which gets the letter
    fun onKeyTap(key: EditableKey) {
        val source = selected
        if (mergeMode && source != null) {
            val problem = when {
                key.code == source.code -> errorSelf
                !key.isLetter -> errorNotLetter
                customizations.find(key.code)?.mergeInto != null -> errorTargetMerged
                else -> null
            }
            if (problem != null) {
                mergeMessage = problem
            } else {
                update(source.code) { it.copy(mergeInto = key.code, hidden = false) }
                mergeMode = false
                mergeMessage = null
            }
        } else {
            selected = key
            mergeMode = false
            mergeMessage = null
        }
    }

    content {
        val labelsByCode = preview?.keys?.associate { it.second.code to it.second.label } ?: emptyMap()
        Column(modifier = Modifier.fillMaxSize()) {
        // Fixed at the top: the real keyboard drawing (same sizes, spacing, theme and font)
        preview?.let { state ->
            KeyboardPreview(state, customizations, selected, ::onKeyTap)
        }
        // Only this lower part scrolls
        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {

        OutlinedButton(
            onClick = { scope.launch { store.keyboard.keyCustomizations.set(customizations.copy(items = emptyList())) } },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(text = stringRes(R.string.settings__key_customization__reset_all))
        }

        // Editing tools for the selected key, shown below the keyboard
        val key = selected
        if (key == null) {
            Text(
                text = stringRes(R.string.settings__key_customization__hint),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            val custom = customizations.find(key.code) ?: KeyCustomization(key.code)
            val mergedIntoLabel = custom.mergeInto?.let { labelsByCode[it] }
            val hasMergedKeys = customizations.mergedInto(key.code).isNotEmpty()
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "${stringRes(R.string.settings__key_customization__key)}: ${key.label}",
                    style = MaterialTheme.typography.titleMedium,
                )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = stringRes(R.string.settings__key_customization__hide),
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = custom.hidden,
                            onCheckedChange = { checked -> update(key.code) { it.copy(hidden = checked) } },
                        )
                    }
                    if (mergeMode) {
                        // Waiting for the user to tap the key which should get the letter of the selected key
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                                Text(
                                    text = mergeMessage
                                        ?: stringRes(R.string.ui__key_merge__pick, "key" to key.label),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                                TextButton(onClick = { mergeMode = false; mergeMessage = null }) {
                                    Text(stringRes(R.string.action__cancel))
                                }
                            }
                        }
                    } else if (custom.mergeInto != null) {
                        Text(
                            text = stringRes(
                                R.string.ui__key_merge__merged_into,
                                "key" to key.label,
                                "target" to (mergedIntoLabel ?: "?"),
                            ),
                        )
                        OutlinedButton(onClick = { update(key.code) { it.copy(mergeInto = null) } }) {
                            Text(stringRes(R.string.ui__key_merge__undo))
                        }
                    } else if (key.isLetter) {
                        if (hasMergedKeys) {
                            Text(
                                text = stringRes(
                                    R.string.ui__key_merge__has_merged,
                                    "keys" to customizations.mergedInto(key.code)
                                        .mapNotNull { labelsByCode[it] }.joinToString(" "),
                                ),
                            )
                        } else {
                            OutlinedButton(onClick = { mergeMode = true; mergeMessage = null }) {
                                Text(stringRes(R.string.ui__key_merge__button))
                            }
                            Text(
                                text = stringRes(R.string.ui__key_merge__help),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                    ColorChooser(
                        label = stringRes(R.string.settings__key_customization__background),
                        current = custom.background,
                        onChange = { color -> update(key.code) { it.copy(background = color) } },
                    )
                    ColorChooser(
                        label = stringRes(R.string.settings__key_customization__text_color),
                        current = custom.foreground,
                        onChange = { color -> update(key.code) { it.copy(foreground = color) } },
                    )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { update(key.code) { KeyCustomization(it.code) } }) {
                        Text(stringRes(R.string.settings__key_customization__reset_key))
                    }
                    TextButton(onClick = { selected = null }) {
                        Text(stringRes(R.string.action__ok))
                    }
                }
            }
        }
        }
        }
    }

}

/**
 * The real keyboard (the same drawing code, so the same key sizes, spacing, theme, font and key colors), not touchable
 * for typing. Keys removed or merged by the user are shown dimmed with a line through them. A tap selects a key.
 */
@Composable
private fun KeyboardPreview(
    state: PreviewState,
    customizations: KeyCustomizations,
    selected: EditableKey?,
    onTap: (EditableKey) -> Unit,
) {
    // Read outside of the keyboard theme, which has its own default colors
    val primary = MaterialTheme.colorScheme.primary
    val tapState = rememberUpdatedState(onTap)
    FlorisImeTheme {
        ProvideKeyboardRowBaseHeight {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                SnyggBox(
                    elementName = FlorisImeUi.Window.elementName,
                    modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                    allowClip = false,
                ) {
                    UiThemeBackgroundImage(Modifier.matchParentSize())
                    ProvideKeyboardFont {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            TextKeyboardLayout(evaluator = state.evaluator, isPreview = true)
                            Canvas(
                                modifier = Modifier
                                    .matchParentSize()
                                    .pointerInput(state) {
                                        detectTapGestures { offset ->
                                            state.keys.firstOrNull { it.first.touchBounds.contains(offset.x, offset.y) }
                                                ?.let { tapState.value(it.second) }
                                        }
                                    },
                            ) {
                                val corner = CornerRadius(8.dp.toPx())
                                for ((key, editable) in state.keys) {
                                    val b = key.visibleBounds
                                    val topLeft = Offset(b.left, b.top)
                                    val size = Size(b.width, b.height)
                                    val custom = customizations.find(editable.code)
                                    if (custom?.hidden == true || custom?.mergeInto != null) {
                                        drawRoundRect(Color.Black.copy(alpha = 0.5f), topLeft, size, corner)
                                        val y = b.top + b.height / 2f
                                        drawLine(
                                            Color.White,
                                            Offset(b.left + b.width * 0.2f, y),
                                            Offset(b.right - b.width * 0.2f, y),
                                            strokeWidth = 2.dp.toPx(),
                                        )
                                    }
                                    if (editable == selected) {
                                        drawRoundRect(primary, topLeft, size, corner, style = Stroke(3.dp.toPx()))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ColorChooser(
    label: String,
    current: Int?,
    onChange: (Int?) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelLarge)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // "Default" swatch: removes the override
            Surface(
                modifier = Modifier
                    .size(36.dp)
                    .clickable { onChange(null) },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(
                    if (current == null) 3.dp else 1.dp,
                    if (current == null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                ),
            ) {
                Box(contentAlignment = Alignment.Center) { Text("∅") }
            }
            for (preset in ColorPresets) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(preset), CircleShape)
                        .clickable { onChange(preset) },
                ) {
                    if (current == preset) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(Color.Transparent, CircleShape)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text("✓", color = if (preset == 0xFF000000.toInt()) Color.White else Color.Black)
                        }
                    }
                }
            }
        }
    }
}
