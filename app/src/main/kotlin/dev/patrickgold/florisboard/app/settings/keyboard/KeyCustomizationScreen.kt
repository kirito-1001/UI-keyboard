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
import org.florisboard.lib.compose.autoMirrorForRtl
import org.florisboard.lib.compose.FlorisIconButton
import dev.patrickgold.florisboard.app.LocalNavController
import androidx.compose.ui.draw.clip
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.Icon
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import dev.patrickgold.florisboard.ime.keyboard.PopupItem
import kotlin.math.roundToInt
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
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
import dev.patrickgold.florisboard.ime.uikb.rememberKeyShapeOverride
import org.florisboard.lib.snygg.ui.LocalSnyggColorOverride
import org.florisboard.lib.snygg.ui.SnyggBox
import org.florisboard.lib.snygg.ui.SnyggColorOverride
import org.florisboard.lib.snygg.ui.SnyggIcon
import org.florisboard.lib.snygg.ui.SnyggText
import dev.patrickgold.florisboard.ime.uikb.UiPreviewEvaluator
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
import androidx.compose.material3.CircularProgressIndicator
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
import dev.patrickgold.florisboard.lib.observeAsNonNullState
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

/** A long-press item shown in the editor. Locked items (merged letters, special keys) can not be moved. */
private data class PopupEntry(val item: PopupItem, val locked: Boolean, val merged: Boolean)

/** An item which is being dragged, [position] is in window coordinates. [fromTray] is true when it comes from the tray. */
private data class DragState(val item: PopupItem, val fromTray: Boolean, val position: Offset)

/**
 * A small square for a long-press item. A long press starts dragging it ([onDragStart] with the window position,
 * [onDrag] while moving, [onDragEnd] with true when the gesture was cancelled).
 */
@Composable
private fun PopupSquare(
    label: String,
    size: Dp,
    merged: Boolean,
    faded: Boolean,
    dragEnabled: Boolean,
    onDragStart: (Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var origin by remember { mutableStateOf(Offset.Zero) }
    val startCallback by rememberUpdatedState(onDragStart)
    val dragCallback by rememberUpdatedState(onDrag)
    val endCallback by rememberUpdatedState(onDragEnd)
    Box(
        modifier = modifier
            .size(size)
            .alpha(if (faded) 0.35f else 1f)
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(10.dp))
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .onGloballyPositioned { origin = it.positionInRoot() }
            .pointerInput(dragEnabled) {
                if (dragEnabled) {
                    var position = Offset.Zero
                    detectDragGesturesAfterLongPress(
                        onDragStart = { local ->
                            position = origin + local
                            startCallback(position)
                        },
                        onDrag = { change, amount ->
                            change.consume()
                            position += amount
                            dragCallback(position)
                        },
                        onDragEnd = { endCallback(false) },
                        onDragCancel = { endCallback(true) },
                    )
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
        if (merged) {
            // Small mark: this letter was merged into the key, it is removed with "undo merge" only
            Text(
                text = "🔗",
                fontSize = 10.sp,
                modifier = Modifier.align(Alignment.TopEnd).padding(3.dp),
            )
        }
    }
}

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
    val savedCustomizations by store.keyboard.keyCustomizations.observeAsState()
    val navController = LocalNavController.current
    // The changes are kept here until the user presses Save
    var draft by remember { mutableStateOf<KeyCustomizations?>(null) }
    val customizations: KeyCustomizations = draft ?: savedCustomizations
    val hasChanges = draft != null && draft != savedCustomizations
    var showLeaveDialog by remember { mutableStateOf(false) }
    val activeSubtype by subtypeManager.activeSubtypeFlow.collectAsState()

    var preview by remember { mutableStateOf<PreviewState?>(null) }
    var selected by remember { mutableStateOf<EditableKey?>(null) }
    // True while the user picks the key which should get the long-press letter of the selected key
    var mergeMode by remember { mutableStateOf(false) }
    var mergeMessage by remember { mutableStateOf<String?>(null) }

    // Built once per language (not on every change: key colors and the removed / merged marks are read live), and on a
    // background thread, so opening the screen stays smooth
    // The layouts are indexed in the background after the app starts. Before that the keyboard would be computed
    // empty (and never rebuilt), so wait until the index is there and try again if the result is empty.
    val layoutIndex by keyboardManager.resources.layouts.observeAsNonNullState()
    val popupIndex by keyboardManager.resources.popupMappings.observeAsNonNullState()
    val resourcesReady = layoutIndex.isNotEmpty() && popupIndex.isNotEmpty()
    LaunchedEffect(activeSubtype, resourcesReady) {
        if (!resourcesReady) return@LaunchedEffect
        val appContext = context.applicationContext
        var attempts = 0
        while (attempts < 8) {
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
        if (built.keys.isNotEmpty()) {
            preview = built
            break
        }
        attempts++
        kotlinx.coroutines.delay(1000)
        }
    }

    fun update(code: Int, transform: (KeyCustomization) -> KeyCustomization) {
        draft = customizations.update(code, transform)
    }

    /** Writes the draft into the settings; [then] runs afterwards. */
    fun commit(then: () -> Unit = {}) {
        val toSave = draft
        if (toSave == null) {
            then()
            return
        }
        scope.launch {
            store.keyboard.keyCustomizations.set(toSave)
            draft = null
            then()
        }
    }

    fun goBack() {
        if (hasChanges) showLeaveDialog = true else navController.popBackStack()
    }

    // The preview shows the draft before it is saved
    SideEffect { preview?.evaluator?.customizationsOverride = customizations }

    navigationIcon {
        FlorisIconButton(
            onClick = { goBack() },
            modifier = Modifier.autoMirrorForRtl(),
            icon = Icons.AutoMirrored.Filled.ArrowBack,
        )
    }

    actions {
        val saveColor = if (hasChanges) Color(0xFF43D17A) else MaterialTheme.colorScheme.surfaceVariant
        val saveTextColor = if (hasChanges) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(saveColor)
                .clickable(enabled = hasChanges) { commit() }
                .padding(horizontal = 20.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringRes(R.string.ui__keys__save), color = saveTextColor)
        }
    }

    BackHandler(enabled = hasChanges) { showLeaveDialog = true }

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

    // Moving long-press items: the item which is being dragged (position in window coordinates) and the areas
    // which accept a drop
    var drag by remember { mutableStateOf<DragState?>(null) }
    var trayBounds by remember { mutableStateOf<Rect?>(null) }
    var rowBounds by remember { mutableStateOf<Rect?>(null) }
    var rootOrigin by remember { mutableStateOf(Offset.Zero) }

    fun edit(next: KeyCustomizations) {
        draft = next
    }

    content {
        val labelsByCode = preview?.keys?.associate { it.second.code to it.second.label } ?: emptyMap()
        val density = LocalDensity.current
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned { rootOrigin = it.positionInRoot() },
        ) {
        Column(modifier = Modifier.fillMaxSize()) {
        // Fixed at the top: the real keyboard drawing (same sizes, spacing, theme and font)
        val previewState = preview
        if (previewState == null) {
            Box(modifier = Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            KeyboardPreview(previewState, customizations, selected, ::onKeyTap)
        }
        // Only this lower part scrolls
        Column(modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())) {

        // Editing tools for the selected key, shown below the keyboard
        val key = selected
        if (key == null) {
            if (preview != null) Text(
                text = stringRes(R.string.settings__key_customization__hint),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp),
            )
        } else {
            val custom = customizations.find(key.code) ?: KeyCustomization(key.code)
            val mergedIntoLabel = custom.mergeInto?.let { labelsByCode[it] }
            val hasMergedKeys = customizations.mergedInto(key.code).isNotEmpty()
            val mergedLetters = customizations.mergedInto(key.code)
            val hintConfiguration = store.keyboard.keyHintConfiguration()
            // The long-press items of the selected key as the real keyboard shows them (merged letters included)
            val entries: List<PopupEntry> = remember(key.code, preview, custom.removedPopups, custom.addedPopups, mergedLetters) {
                val state = preview
                val source = state?.keys?.firstOrNull { it.second.code == key.code }?.first
                if (state == null || source == null) {
                    emptyList<PopupEntry>()
                } else {
                    val temp = TextKey(source.data)
                    temp.computedSymbolHint = source.computedSymbolHint
                    temp.computedNumberHint = source.computedNumberHint
                    temp.compute(state.evaluator, popupEdits = false)
                    val base = temp.computedPopups.getPopupKeys(hintConfiguration).toList()
                        .filter { it.code != KeyCode.UNSPECIFIED }
                        .distinctBy { it.code }
                    val shown = base.filter { it.code !in custom.removedPopups }.map {
                        val label = it.label.ifBlank { if (it.code > 0) String(Character.toChars(it.code)) else "" }
                        val merged = normalizeKeyCode(it.code) in mergedLetters
                        PopupEntry(PopupItem(it.code, label), locked = it.code <= 0 || merged, merged = merged)
                    }
                    shown + custom.addedPopups.filter { added -> base.none { it.code == added.code } }
                        .map { PopupEntry(it, locked = false, merged = false) }
                }
            }
            val dragging = drag
            val hoverRow = dragging != null && dragging.fromTray && rowBounds?.contains(dragging.position) == true
            val hoverTray = dragging != null && !dragging.fromTray && trayBounds?.contains(dragging.position) == true

            fun moveToTray(item: PopupItem) {
                val current = customizations.find(key.code) ?: KeyCustomization(key.code)
                val changed = if (current.addedPopups.any { it.code == item.code }) {
                    current.copy(addedPopups = current.addedPopups.filter { it.code != item.code })
                } else {
                    current.copy(removedPopups = (current.removedPopups + item.code).distinct())
                }
                val next = customizations.update(key.code) { changed }
                edit(next.copy(tray = next.tray.filter { it.code != item.code } + item.copy(fromKey = normalizeKeyCode(key.code))))
            }

            fun moveToKey(item: PopupItem) {
                // Already in the menu of this key: nothing to do, the item stays in the tray
                if (entries.any { it.item.code == item.code }) return
                val current = customizations.find(key.code) ?: KeyCustomization(key.code)
                val changed = if (item.code in current.removedPopups) {
                    current.copy(removedPopups = current.removedPopups.filter { it != item.code })
                } else {
                    current.copy(addedPopups = current.addedPopups + item.copy(fromKey = 0))
                }
                val next = customizations.update(key.code) { changed }
                edit(next.copy(tray = next.tray.filter { it.code != item.code }))
            }

            fun returnToOrigin(item: PopupItem) {
                // Give the item back to the key it was taken out of; without a known key it only leaves the tray
                var next = customizations
                if (item.fromKey != 0) {
                    next = next.update(item.fromKey) { current ->
                        if (item.code in current.removedPopups) {
                            current.copy(removedPopups = current.removedPopups.filter { it != item.code })
                        } else if (current.addedPopups.none { it.code == item.code }) {
                            current.copy(addedPopups = current.addedPopups + item.copy(fromKey = 0))
                        } else {
                            current
                        }
                    }
                }
                edit(next.copy(tray = next.tray.filter { it.code != item.code }))
            }

            fun endDrag(cancelled: Boolean) {
                val d = drag
                drag = null
                if (d == null || cancelled) return
                if (!d.fromTray && trayBounds?.contains(d.position) == true) {
                    moveToTray(d.item)
                } else if (d.fromTray && rowBounds?.contains(d.position) == true) {
                    moveToKey(d.item)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // The tray: items taken out of a key wait here until they are dropped into another key
                val trayColor = if (hoverTray) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.outline
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .onGloballyPositioned { trayBounds = it.boundsInRoot() }
                        .drawBehind {
                            val width = (if (hoverTray) 2.dp else 1.dp).toPx()
                            drawRoundRect(
                                color = trayColor,
                                topLeft = Offset(width / 2f, width / 2f),
                                size = Size(size.width - width, size.height - width),
                                cornerRadius = CornerRadius(14.dp.toPx()),
                                style = Stroke(
                                    width = width,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f)),
                                ),
                            )
                        }
                        .padding(8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (customizations.tray.isEmpty()) {
                        Text(
                            text = stringRes(R.string.ui__popup_edit__drop_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                        )
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            for (item in customizations.tray) {
                                Box(modifier = Modifier.size(44.dp)) {
                                    PopupSquare(
                                        label = item.label,
                                        size = 40.dp,
                                        merged = false,
                                        faded = dragging != null && dragging.fromTray && dragging.item.code == item.code,
                                        dragEnabled = true,
                                        modifier = Modifier.align(Alignment.BottomStart),
                                        onDragStart = { pos -> drag = DragState(item, true, pos) },
                                        onDrag = { pos -> drag = drag?.copy(position = pos) },
                                        onDragEnd = { cancelled -> endDrag(cancelled) },
                                    )
                                    // Give the item back to the key it came from
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(16.dp)
                                            .background(Color(0xFFCD2D32), CircleShape)
                                            .clickable { returnToOrigin(item) },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Canvas(modifier = Modifier.size(16.dp)) {
                                            val c = size.width / 2f
                                            val a = size.width * 0.18f
                                            val w = 1.5.dp.toPx()
                                            drawLine(Color.White, Offset(c - a, c - a), Offset(c + a, c + a), w, StrokeCap.Round)
                                            drawLine(Color.White, Offset(c + a, c - a), Offset(c - a, c + a), w, StrokeCap.Round)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Text(
                    text = "${stringRes(R.string.settings__key_customization__key)}:",
                    style = MaterialTheme.typography.titleMedium,
                )
                // The long-press items of the key (swipe sideways when there are many), above the key itself. The whole
                // area (row + key) accepts items dragged from the tray.
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { rowBounds = it.boundsInRoot() },
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Arrows on both sides tell that there are more items; they point outwards and only show on the
                    // side where more items wait. (Fixed left-to-right so that they never mirror.)
                    val itemsScroll = rememberScrollState()
                    val itemsDirection = LocalLayoutDirection.current
                    val moreItems = entries.size > 4
                    val moreOnLeft = if (itemsDirection == LayoutDirection.Rtl) itemsScroll.canScrollForward
                    else itemsScroll.canScrollBackward
                    val moreOnRight = if (itemsDirection == LayoutDirection.Rtl) itemsScroll.canScrollBackward
                    else itemsScroll.canScrollForward
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (moreItems) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp).alpha(if (moreOnLeft) 1f else 0f),
                            )
                        }
                        CompositionLocalProvider(LocalLayoutDirection provides itemsDirection) {
                        Box(
                            modifier = Modifier
                                .border(
                                    width = if (hoverRow) 2.dp else 1.dp,
                                    color = if (hoverRow) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = RoundedCornerShape(12.dp),
                                )
                                .padding(4.dp)
                                .heightIn(min = 40.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (entries.isEmpty()) {
                                Text(
                                    text = stringRes(R.string.ui__popup_edit__empty),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp),
                                )
                            } else {
                                Row(
                                    // Four squares (4 x 40dp + 3 gaps) are visible, the rest by swiping sideways
                                    modifier = Modifier
                                        .widthIn(max = 40.dp * 4 + 6.dp * 3)
                                        // Rounded cut at both ends (same radius as the inside of the frame)
                                        .clip(RoundedCornerShape(8.dp))
                                        .horizontalScroll(itemsScroll),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    for (entry in entries) {
                                        PopupSquare(
                                            label = entry.item.label,
                                            size = 40.dp,
                                            merged = entry.merged,
                                            faded = dragging != null && !dragging.fromTray && dragging.item.code == entry.item.code,
                                            dragEnabled = !entry.locked,
                                            onDragStart = { pos -> drag = DragState(entry.item, false, pos) },
                                            onDrag = { pos -> drag = drag?.copy(position = pos) },
                                            onDragEnd = { cancelled -> endDrag(cancelled) },
                                        )
                                    }
                                }
                            }
                        }
                        }
                        if (moreItems) {
                            Icon(
                                imageVector = Icons.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp).alpha(if (moreOnRight) 1f else 0f),
                            )
                        }
                    }
                    }
                    // The key itself: drawn like the real key (same size, theme, corners, font and colors), 60% bigger
                    preview?.let { state -> BigKeyPreview(state, key.code, custom) }
                }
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

        // At the end of the page
        OutlinedButton(
            onClick = { edit(KeyCustomizations()) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Text(text = stringRes(R.string.settings__key_customization__reset_all))
        }
        }
        }
        if (showLeaveDialog) {
            AlertDialog(
                onDismissRequest = { showLeaveDialog = false },
                title = { Text(stringRes(R.string.ui__keys__leave_title)) },
                text = { Text(stringRes(R.string.ui__keys__leave_text)) },
                confirmButton = {
                    TextButton(onClick = {
                        showLeaveDialog = false
                        commit { navController.popBackStack() }
                    }) { Text(stringRes(R.string.ui__keys__save)) }
                },
                dismissButton = {
                    Row {
                        TextButton(onClick = {
                            showLeaveDialog = false
                            draft = null
                            navController.popBackStack()
                        }) { Text(stringRes(R.string.ui__keys__discard)) }
                        TextButton(onClick = { showLeaveDialog = false }) { Text(stringRes(R.string.action__cancel)) }
                    }
                },
            )
        }
        // The item which is being dragged follows the finger. It is anchored to the physical top-left corner of
        // the window (AbsoluteAlignment): in the right-to-left layout the normal start is the right edge, which
        // put it far from the finger.
        drag?.let { d ->
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.TopLeft)
                    .absoluteOffset {
                        // absoluteOffset: the layout is right-to-left in Arabic and offset would mirror the movement
                        val half = with(density) { 20.dp.toPx() }
                        IntOffset(
                            (d.position.x - rootOrigin.x - half).roundToInt(),
                            (d.position.y - rootOrigin.y - half).roundToInt(),
                        )
                    }
                    .size(40.dp)
                    .alpha(0.92f)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(d.item.label, fontSize = 18.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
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
                // No keyboard window background here: the keys sit on the color of the page
                Box(modifier = Modifier.fillMaxWidth().wrapContentHeight()) {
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
                                    val edited = (custom != null && !custom.isDefault) || customizations.mergedInto(editable.code).isNotEmpty()
                                    if (edited) {
                                        // Small gear in the bottom-left corner: this key was changed by the user
                                        val r = 7.dp.toPx()
                                        val c = Offset(b.left + 3.dp.toPx() + r, b.bottom - 3.dp.toPx() - r)
                                        drawCircle(Color(0xFF2E7D32), r, c)
                                        drawCircle(Color.White, r, c, style = Stroke(1.dp.toPx()))
                                        drawCircle(Color.White, r * 0.38f, c, style = Stroke(r * 0.22f))
                                        for (i in 0 until 8) {
                                            val ang = i * Math.PI / 4.0
                                            val dx = Math.cos(ang).toFloat()
                                            val dy = Math.sin(ang).toFloat()
                                            drawLine(
                                                Color.White,
                                                Offset(c.x + dx * r * 0.45f, c.y + dy * r * 0.45f),
                                                Offset(c.x + dx * r * 0.7f, c.y + dy * r * 0.7f),
                                                strokeWidth = r * 0.26f,
                                            )
                                        }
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

/**
 * The selected key drawn like the real one (same size, theme, corner shape, font and key colors) but 60% bigger:
 * the whole drawing is done with a density 1.6 times larger, so sizes, corners and text grow together.
 */
@Composable
private fun BigKeyPreview(state: PreviewState, code: Int, custom: KeyCustomization) {
    val textKey = state.keys.firstOrNull { it.second.code == code }?.first ?: return
    val density = LocalDensity.current
    val keySize = with(density) { textKey.visibleBounds.size.toDpSize() }
    val attributes = mapOf(
        FlorisImeUi.Attr.Code to textKey.computedData.code,
        FlorisImeUi.Attr.Mode to state.evaluator.keyboard.mode.toString(),
        FlorisImeUi.Attr.ShiftState to state.evaluator.state.inputShiftState.toString(),
    )
    val colorOverride = if (custom.background != null || custom.foreground != null) {
        SnyggColorOverride(
            elementName = FlorisImeUi.Key.elementName,
            background = custom.background?.let { Color(it) },
            foreground = custom.foreground?.let { Color(it) },
        )
    } else {
        null
    }
    FlorisImeTheme {
        CompositionLocalProvider(
            LocalLayoutDirection provides LayoutDirection.Ltr,
            LocalDensity provides Density(density.density * 1.6f, density.fontScale),
            LocalSnyggColorOverride provides colorOverride,
        ) {
            ProvideKeyboardFont {
                SnyggBox(
                    FlorisImeUi.Key.elementName,
                    attributes = attributes,
                    shapeOverride = rememberKeyShapeOverride(),
                    modifier = Modifier.requiredSize(keySize),
                ) {
                    textKey.label?.let { label ->
                        SnyggText(
                            modifier = Modifier.wrapContentSize().align(Alignment.Center),
                            text = label,
                        )
                    }
                    textKey.foregroundImageVector?.let { imageVector ->
                        SnyggIcon(
                            modifier = Modifier.align(Alignment.Center),
                            imageVector = imageVector,
                            contentDescription = null,
                        )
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
