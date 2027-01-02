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

package dev.patrickgold.florisboard.app.settings.vault

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.zIndex
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import dev.patrickgold.jetpref.datastore.model.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import dev.patrickgold.florisboard.R
import kotlinx.coroutines.launch
import android.graphics.Bitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import dev.patrickgold.florisboard.app.settings.theme.UiImageEditorDialog
import dev.patrickgold.florisboard.app.settings.theme.uiDecodeBitmap
import dev.patrickgold.florisboard.app.settings.theme.uiRenderEdited
import dev.patrickgold.florisboard.ime.uikb.UiIcons
import dev.patrickgold.florisboard.ime.uikb.UiVault
import dev.patrickgold.florisboard.ime.uikb.UiVaultAuthActivity
import dev.patrickgold.florisboard.ime.uikb.VaultCard
import dev.patrickgold.florisboard.ime.uikb.VaultEntryCard
import dev.patrickgold.florisboard.ime.uikb.VaultLogin
import dev.patrickgold.florisboard.ime.uikb.vaultCardViews
import dev.patrickgold.florisboard.ime.uikb.vaultLoginViews
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import org.florisboard.lib.compose.stringRes

@Composable
fun VaultScreen() = FlorisScreen {
    title = stringRes(R.string.ui__vault__title)
    previewFieldVisible = false
    // The body scrolls itself, so that a card can be dragged to the screen edge and scroll the page
    scrollable = false

    content {
        VaultScreenBody()
    }
}

@Composable
private fun VaultScreenBody() {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var authRunning by remember { mutableStateOf(false) }
    val authLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        authRunning = false
    }
    fun askAuth() {
        if (authRunning || UiVault.settingsUnlocked) return
        if (UiVault.checkedRecently()) {
            UiVault.unlock(context, "settings")
            return
        }
        authRunning = true
        runCatching {
            authLauncher.launch(
                Intent(context, UiVaultAuthActivity::class.java).putExtra(UiVaultAuthActivity.EXTRA_TARGET, "settings")
            )
        }.onFailure { authRunning = false }
    }
    val scope = androidx.compose.runtime.rememberCoroutineScope()

    // Asks for the fingerprint / lock when the screen comes to the front, and locks again when the app is left
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                // Not at once: the screen is still opening (from the keyboard or the app list)
                scope.launch {
                    kotlinx.coroutines.delay(450)
                    if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) askAuth()
                }
            }
            if (event == Lifecycle.Event.ON_STOP && !UiVault.pickerOpen) UiVault.lockSettings()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            UiVault.lockSettings()
        }
    }

    var tab by remember { mutableIntStateOf(0) }
    var showDuration by remember { mutableStateOf(false) }
    val lockPrefs by dev.patrickgold.florisboard.app.FlorisPreferenceStore
    val secondsPref = lockPrefs.smartbar.uiVaultLockSeconds
    val seconds by secondsPref.observeAsState()
    val autoFill by lockPrefs.smartbar.uiVaultAutoFill.observeAsState()
    val fillFallback by lockPrefs.smartbar.uiVaultFillFallback.observeAsState()
    val offerSave by lockPrefs.smartbar.uiVaultOfferSave.observeAsState()
    var editCard by remember { mutableStateOf<VaultCard?>(null) }
    var editLogin by remember { mutableStateOf<VaultLogin?>(null) }
    var menuFor by remember { mutableStateOf<String?>(null) }
    var pickFor by remember { mutableStateOf<String?>(null) }
    var pickIsCard by remember { mutableStateOf(true) }

    // The picked picture is cropped / adjusted in the same editor as the theme pictures before it is saved
    var editBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var editFor by remember { mutableStateOf<String?>(null) }
    var editIsCard by remember { mutableStateOf(true) }
    val vaultScope = androidx.compose.runtime.rememberCoroutineScope()

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        UiVault.pickerOpen = false
        val id = pickFor
        pickFor = null
        if (uri != null && id != null) {
            val isCard = pickIsCard
            vaultScope.launch {
                val bmp = withContext(Dispatchers.IO) { uiDecodeBitmap(context, uri, 2400) }
                if (bmp != null) {
                    editFor = id
                    editIsCard = isCard
                    editBitmap = bmp
                }
            }
        }
    }
    fun pickImage(id: String, isCard: Boolean) {
        pickFor = id
        pickIsCard = isCard
        UiVault.pickerOpen = true
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    val editing = editBitmap
    val editId = editFor
    if (editing != null && editId != null) {
        UiImageEditorDialog(
            bitmap = editing,
            aspect = VaultImageAspect,
            onCancel = {
                editBitmap = null
                editFor = null
            },
            onDone = { edit ->
                val isCard = editIsCard
                editBitmap = null
                editFor = null
                vaultScope.launch {
                    val saved = withContext(Dispatchers.IO) {
                        val out = uiRenderEdited(editing, edit, VaultImageAspect, 900)
                        UiVault.saveBitmap(context, editId, out)
                    }
                    if (saved) {
                        runCatching {
                            if (isCard) {
                                UiVault.data.cards.firstOrNull { it.id == editId }?.let { UiVault.upsertCard(context, it.copy(hasImage = true)) }
                            } else {
                                UiVault.data.logins.firstOrNull { it.id == editId }?.let { UiVault.upsertLogin(context, it.copy(hasImage = true)) }
                            }
                        }
                    }
                }
            },
        )
    }

    if (!UiVault.settingsUnlocked) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = stringRes(R.string.ui__vault__locked), style = MaterialTheme.typography.bodyLarge)
            Button(onClick = { askAuth() }) { Text(stringRes(R.string.ui__vault__unlock)) }
        }
        return
    }


    val label: @Composable (String, Boolean) -> Unit = { text, bold ->
        Text(
            text = text,
            style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = androidx.compose.material3.LocalContentColor.current,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
        )
    }

    // Reordering the entries (long press + drag)
    val pageScroll = androidx.compose.foundation.rememberScrollState()
    val cardSizes = remember { androidx.compose.runtime.mutableStateMapOf<String, Int>() }
    val cardWinTops = remember { HashMap<String, Float>() }
    var dragId by remember { mutableStateOf<String?>(null) }
    var liveOrder by remember { mutableStateOf<List<String>>(emptyList()) }
    var dragY by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var pointerWinY by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var viewTop by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    var viewBottom by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { c ->
                val pos = c.positionInWindow()
                viewTop = pos.y
                viewBottom = pos.y + c.size.height
            }
            .verticalScroll(pageScroll)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Three tabs of the same size, each with its icon (cards, passkeys, options)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        ) {
            VaultTabButton(
                text = stringRes(R.string.ui__vault__tab_cards),
                icon = UiIcons.Cards,
                selected = tab == 0,
                modifier = Modifier.weight(1f),
            ) { tab = 0 }
            VaultTabButton(
                text = stringRes(R.string.ui__vault__tab_logins),
                icon = UiIcons.Key,
                selected = tab == 1,
                modifier = Modifier.weight(1f),
            ) { tab = 1 }
            VaultTabButton(
                text = stringRes(R.string.ui__vault__tab_options),
                icon = Icons.Filled.Settings,
                selected = tab == 2,
                modifier = Modifier.weight(1f),
            ) { tab = 2 }
        }
        // The three options at the top: unlock duration, automatic filling, fallback order
        // Same look as the other settings: one group, big corners at the top and bottom, small ones between, 3dp gap
        val groupCard = dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor.current ?: MaterialTheme.colorScheme.surface
        val bigCorner = 23.dp
        val smallCorner = 7.dp
        if (tab == 2) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(androidx.compose.foundation.shape.RoundedCornerShape(bigCorner, bigCorner, smallCorner, smallCorner))
                        .background(groupCard)
                        .clickable { showDuration = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringRes(R.string.ui__vault__lock_duration),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = seconds.toString() + " " + stringRes(R.string.ui__vault__seconds_short),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(50))
                            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f))
                            .padding(horizontal = 14.dp, vertical = 5.dp),
                    )
                }
                VaultSwitchRow(
                    title = stringRes(R.string.ui__vault__auto_fill),
                    summary = stringRes(R.string.ui__vault__auto_fill_summary),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(smallCorner),
                    color = groupCard,
                    checked = autoFill,
                    onChange = { v -> scope.launch { lockPrefs.smartbar.uiVaultAutoFill.set(v) } },
                )
                VaultSwitchRow(
                    title = stringRes(R.string.ui__vault__fill_fallback),
                    summary = stringRes(R.string.ui__vault__fill_fallback_summary),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(smallCorner),
                    color = groupCard,
                    checked = fillFallback,
                    onChange = { v -> scope.launch { lockPrefs.smartbar.uiVaultFillFallback.set(v) } },
                )
                VaultSwitchRow(
                    title = stringRes(R.string.ui__vault__offer_save),
                    summary = stringRes(R.string.ui__vault__offer_save_summary),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(smallCorner, smallCorner, bigCorner, bigCorner),
                    color = groupCard,
                    checked = offerSave,
                    onChange = { v -> scope.launch { lockPrefs.smartbar.uiVaultOfferSave.set(v) } },
                )
            }
        }
        if (UiVault.unreadable) {
            Text(
                text = stringRes(R.string.ui__vault__unreadable),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        if (tab != 2) Text(
            text = stringRes(R.string.ui__vault__image_warning),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (tab == 0) {
            Button(onClick = { editCard = VaultCard(id = UiVault.newId()) }) {
                Text(stringRes(R.string.ui__vault__add_card))
            }
        } else if (tab == 1) {
            Button(onClick = { editLogin = VaultLogin(id = UiVault.newId()) }) {
                Text(stringRes(R.string.ui__vault__add_login))
            }
        }

        val entries = if (tab == 0) vaultCardViews(UiVault.data.cards) else if (tab == 1) vaultLoginViews(UiVault.data.logins) else emptyList()
        if (entries.isEmpty() && tab != 2) {
            Text(text = stringRes(R.string.ui__vault__empty), style = MaterialTheme.typography.bodyMedium)
        }
        val entriesNow = androidx.compose.runtime.rememberUpdatedState(entries)
        fun topOf(list: List<String>, id: String): Float {
            var t = 0f
            for (x in list) {
                if (x == id) break
                t += (cardSizes[x] ?: 0)
            }
            return t
        }
        // Moves the dragged card by [dy]; it changes places with a neighbour when it is over half of it
        fun applyDrag(dy: Float) {
            val id = dragId ?: return
            dragY += dy
            var order = liveOrder
            var idx = order.indexOf(id)
            if (idx < 0) return
            while (idx < order.size - 1) {
                val h = (cardSizes[order[idx + 1]] ?: 0).toFloat()
                if (h > 0f && dragY > h / 2f) {
                    order = order.toMutableList().also { java.util.Collections.swap(it, idx, idx + 1) }
                    dragY -= h
                    idx++
                } else break
            }
            while (idx > 0) {
                val h = (cardSizes[order[idx - 1]] ?: 0).toFloat()
                if (h > 0f && dragY < -h / 2f) {
                    order = order.toMutableList().also { java.util.Collections.swap(it, idx, idx - 1) }
                    dragY += h
                    idx--
                } else break
            }
            liveOrder = order
        }
        fun finishDrag(saveOrder: Boolean) {
            val id = dragId
            val order = liveOrder
            dragId = null
            dragY = 0f
            if (id != null && saveOrder && order.isNotEmpty() && order != entriesNow.value.map { it.id }) {
                runCatching {
                    if (tab == 0) UiVault.reorderCards(context, order) else UiVault.reorderLogins(context, order)
                }
            }
        }
        // Near the top / bottom edge of the screen the page scrolls while a card is dragged
        androidx.compose.runtime.LaunchedEffect(dragId) {
            if (dragId == null) return@LaunchedEffect
            while (true) {
                val edge = 140f
                var speed = 0f
                if (pointerWinY < viewTop + edge) {
                    speed = -((viewTop + edge - pointerWinY) / edge).coerceIn(0f, 1f) * 28f
                } else if (pointerWinY > viewBottom - edge) {
                    speed = ((pointerWinY - (viewBottom - edge)) / edge).coerceIn(0f, 1f) * 28f
                }
                if (speed != 0f) {
                    val used = pageScroll.scrollBy(speed)
                    if (used != 0f) applyDrag(used)
                }
                kotlinx.coroutines.delay(16)
            }
        }
        // The cards bring their own space (frame room), so no extra gap between them
        Column(verticalArrangement = Arrangement.spacedBy(0.dp)) {
        entries.forEach { entry ->
          androidx.compose.runtime.key(entry.id) {
            val ids = entries.map { it.id }
            val isDragged = dragId == entry.id
            val shiftTarget = if (dragId != null && liveOrder.isNotEmpty()) topOf(liveOrder, entry.id) - topOf(ids, entry.id) else 0f
            val animatedShift by androidx.compose.animation.core.animateFloatAsState(
                targetValue = shiftTarget,
                animationSpec = androidx.compose.animation.core.tween(160),
                label = "vaultShift",
            )
            VaultEntryCard(
                entry = entry,
                label = label,
                modifier = Modifier
                    .fillMaxWidth()
                    .onSizeChanged { cardSizes[entry.id] = it.height }
                    .onGloballyPositioned { cardWinTops[entry.id] = it.positionInWindow().y }
                    .pointerInput(entry.id) {
                        detectDragGesturesAfterLongPress(
                            onDragStart = { off ->
                                dragId = entry.id
                                liveOrder = entriesNow.value.map { it.id }
                                dragY = 0f
                                pointerWinY = (cardWinTops[entry.id] ?: 0f) + off.y
                            },
                            onDrag = { change, amount ->
                                change.consume()
                                pointerWinY += amount.y
                                applyDrag(amount.y)
                            },
                            onDragEnd = { finishDrag(true) },
                            onDragCancel = { finishDrag(false) },
                        )
                    }
                    .zIndex(if (isDragged) 1f else 0f)
                    .graphicsLayer {
                        translationY = when {
                            isDragged -> shiftTarget + dragY
                            dragId != null -> animatedShift
                            else -> 0f
                        }
                        if (isDragged) {
                            shadowElevation = 24f
                            shape = RoundedCornerShape(20.dp)
                            clip = false
                        }
                    },
                headerEnd = {
                    Row {
                        androidx.compose.foundation.layout.Box {
                            TextButton(onClick = {
                                if (entry.hasImage) menuFor = entry.id else pickImage(entry.id, tab == 0)
                            }) { Text(stringRes(R.string.ui__vault__background)) }
                            DropdownMenu(expanded = menuFor == entry.id, onDismissRequest = { menuFor = null }) {
                                DropdownMenuItem(
                                    text = { Text(stringRes(R.string.ui__vault__change)) },
                                    onClick = { menuFor = null; pickImage(entry.id, tab == 0) },
                                )
                                DropdownMenuItem(
                                    text = { Text(stringRes(R.string.ui__vault__remove)) },
                                    onClick = {
                                        menuFor = null
                                        UiVault.removeImageFile(context, entry.id)
                                        if (tab == 0) {
                                            UiVault.data.cards.firstOrNull { it.id == entry.id }
                                                ?.let { UiVault.upsertCard(context, it.copy(hasImage = false)) }
                                        } else {
                                            UiVault.data.logins.firstOrNull { it.id == entry.id }
                                                ?.let { UiVault.upsertLogin(context, it.copy(hasImage = false)) }
                                        }
                                    },
                                )
                            }
                        }
                        TextButton(onClick = {
                            if (tab == 0) editCard = UiVault.data.cards.firstOrNull { it.id == entry.id }
                            else editLogin = UiVault.data.logins.firstOrNull { it.id == entry.id }
                        }) { Text(stringRes(R.string.ui__vault__edit)) }
                    }
                },
            )
          }
        }
        }
    }

    editCard?.let { card ->
        var title by remember(card.id) { mutableStateOf(card.title) }
        var holder by remember(card.id) { mutableStateOf(card.holder) }
        var number by remember(card.id) { mutableStateOf(vaultDigitsOnly(card.number, 19)) }
        var expMonth by remember(card.id) { mutableStateOf(vaultSplitExpiry(card.expiry).first) }
        var expYear by remember(card.id) { mutableStateOf(vaultSplitExpiry(card.expiry).second) }
        val exists = UiVault.data.cards.any { it.id == card.id }
        AlertDialog(
            onDismissRequest = { editCard = null },
            properties = androidx.compose.ui.window.DialogProperties(securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn),
            title = { Text(stringRes(R.string.ui__vault__tab_cards)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text(stringRes(R.string.ui__vault__card_title)) }, singleLine = true)
                    OutlinedTextField(holder, { holder = it }, label = { Text(stringRes(R.string.ui__vault__card_holder)) }, singleLine = true)
                    OutlinedTextField(
                        number, { number = vaultDigitsOnly(it, 19) },
                        label = { Text(stringRes(R.string.ui__vault__card_number)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    Text(stringRes(R.string.ui__vault__card_expiry), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            expMonth,
                            { v ->
                                val d = vaultDigitsOnly(v, 2)
                                val n = d.toIntOrNull() ?: 0
                                if (d.isEmpty() || (n <= 12 && !(d.length == 2 && n == 0))) expMonth = d
                            },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text(stringRes(R.string.ui__vault__card_month)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                        OutlinedTextField(
                            expYear, { expYear = vaultDigitsOnly(it, 2) },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text(stringRes(R.string.ui__vault__card_year)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        UiVault.upsertCard(context, card.copy(title = title.trim(), holder = holder.trim(), number = number.trim(), expiry = vaultJoinExpiry(expMonth, expYear)))
                    }
                    editCard = null
                }) { Text(stringRes(R.string.ui__vault__save)) }
            },
            dismissButton = {
                Row {
                    if (exists) {
                        TextButton(onClick = {
                            runCatching { UiVault.deleteCard(context, card.id) }
                            editCard = null
                        }) { Text(stringRes(R.string.ui__vault__delete), color = MaterialTheme.colorScheme.error) }
                    }
                    TextButton(onClick = { editCard = null }) { Text(stringRes(R.string.ui__vault__cancel)) }
                }
            },
        )
    }

    editLogin?.let { login ->
        var site by remember(login.id) { mutableStateOf(login.site) }
        var user by remember(login.id) { mutableStateOf(login.username) }
        var pass by remember(login.id) { mutableStateOf(login.password) }
        var show by remember(login.id) { mutableStateOf(false) }
        val exists = UiVault.data.logins.any { it.id == login.id }
        AlertDialog(
            onDismissRequest = { editLogin = null },
            properties = androidx.compose.ui.window.DialogProperties(securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn),
            title = { Text(stringRes(R.string.ui__vault__tab_logins)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(site, { site = it }, label = { Text(stringRes(R.string.ui__vault__site)) }, singleLine = true)
                    OutlinedTextField(user, { user = it }, label = { Text(stringRes(R.string.ui__vault__username)) }, singleLine = true)
                    OutlinedTextField(
                        pass, { pass = it },
                        label = { Text(stringRes(R.string.ui__vault__password)) },
                        singleLine = true,
                        visualTransformation = if (show) VisualTransformation.None else PasswordVisualTransformation(),
                        trailingIcon = {
                            TextButton(onClick = { show = !show }) {
                                Text(stringRes(if (show) R.string.ui__vault__hide else R.string.ui__vault__show))
                            }
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    runCatching {
                        UiVault.upsertLogin(context, login.copy(site = site.trim(), username = user.trim(), password = pass))
                    }
                    editLogin = null
                }) { Text(stringRes(R.string.ui__vault__save)) }
            },
            dismissButton = {
                Row {
                    if (exists) {
                        TextButton(onClick = {
                            runCatching { UiVault.deleteLogin(context, login.id) }
                            editLogin = null
                        }) { Text(stringRes(R.string.ui__vault__delete), color = MaterialTheme.colorScheme.error) }
                    }
                    TextButton(onClick = { editLogin = null }) { Text(stringRes(R.string.ui__vault__cancel)) }
                }
            },
        )
    }

    if (showDuration) {
        var value by remember { mutableIntStateOf(seconds.coerceIn(5, 60)) }
        AlertDialog(
            onDismissRequest = { showDuration = false },
            title = { Text(stringRes(R.string.ui__vault__lock_duration)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringRes(R.string.ui__vault__lock_duration_help), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        value.toString() + " " + stringRes(R.string.ui__vault__seconds_short),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    dev.patrickgold.jetpref.datastore.ui.UiSlider(
                        value = value.toFloat(),
                        onValueChange = { value = it.toInt().coerceIn(5, 60) },
                        valueRange = 5f..60f,
                        steps = 54,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { secondsPref.set(value) }
                    showDuration = false
                }) { Text(stringRes(R.string.ui__vault__save)) }
            },
            dismissButton = {
                TextButton(onClick = { showDuration = false }) { Text(stringRes(R.string.ui__vault__cancel)) }
            },
        )
    }
}

@Composable
private fun VaultSwitchRow(
    title: String,
    summary: String,
    shape: androidx.compose.ui.graphics.Shape,
    color: androidx.compose.ui.graphics.Color,
    checked: Boolean,
    onChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color)
            .clickable { onChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun VaultActionRow(
    title: String,
    summary: String,
    shape: androidx.compose.ui.graphics.Shape,
    color: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(color)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        Text(
            text = summary,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VaultTabButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit,
) {
    val content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit = {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(5.dp))
        Text(text, maxLines = 1, softWrap = false, style = MaterialTheme.typography.labelLarge)
    }
    // Three tabs share the width, so the side padding is small
    val pad = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 8.dp)
    if (selected) Button(onClick = onClick, modifier = modifier, contentPadding = pad, content = content)
    else OutlinedButton(onClick = onClick, modifier = modifier, contentPadding = pad, content = content)
}

/** Keeps only digits (Arabic-Indic digits become western ones) and limits the length. */
private fun vaultDigitsOnly(text: String, max: Int): String {
    val sb = StringBuilder()
    for (ch in text) {
        val d = Character.digit(ch, 10)
        if (d >= 0) sb.append(('0' + d))
        if (sb.length >= max) break
    }
    return sb.toString()
}

/** Splits a stored expiry such as "12/27" (or "12/2027") into month and 2-digit year. */
private fun vaultSplitExpiry(expiry: String): Pair<String, String> {
    val e = expiry.trim()
    if (e.isEmpty()) return "" to ""
    val slash = e.indexOf('/')
    if (slash >= 0) {
        val m = vaultDigitsOnly(e.substring(0, slash), 2)
        val y = vaultDigitsOnly(e.substring(slash + 1), 4).takeLast(2)
        return m to y
    }
    val d = vaultDigitsOnly(e, 6)
    return if (d.length >= 4) d.take(2) to d.takeLast(2) else d.take(2) to ""
}

/** Builds the stored "MM/YY" text; empty when both parts are empty. */
private fun vaultJoinExpiry(month: String, year: String): String {
    if (month.isEmpty() && year.isEmpty()) return ""
    val m = if (month.isEmpty()) "" else month.padStart(2, '0')
    return "$m/$year"
}

/** Width / height of the crop frame for an entry picture (about the shape of a card). */
private const val VaultImageAspect = 2.4f
