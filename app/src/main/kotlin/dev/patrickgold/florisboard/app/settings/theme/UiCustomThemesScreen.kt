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

package dev.patrickgold.florisboard.app.settings.theme

import dev.patrickgold.florisboard.ime.uikb.UiIcons
import androidx.compose.material.icons.filled.Spellcheck
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.content.FileProvider
import dev.patrickgold.florisboard.ime.uikb.UiThemeShare
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.app.LocalNavController
import dev.patrickgold.florisboard.app.Routes
import dev.patrickgold.florisboard.ime.uikb.UiCustomSlot
import dev.patrickgold.florisboard.ime.uikb.UiCustomTheme
import dev.patrickgold.florisboard.ime.uikb.UiCustomThemes
import dev.patrickgold.florisboard.ime.uikb.rememberUiThemeImage
import dev.patrickgold.florisboard.ime.uikb.uiCustomBackground
import dev.patrickgold.florisboard.ime.uikb.uiCustomKeyColor
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.florisboard.lib.compose.FlorisIconButton
import org.florisboard.lib.compose.autoMirrorForRtl
import org.florisboard.lib.compose.stringRes

private val SaveGreen = Color(0xFF43D17A)

/** Settings > Appearance > Custom themes: the saved custom themes as cards, and the "New" button. */
@Composable
fun UiCustomThemesScreen() = FlorisScreen {
    title = stringRes(R.string.ui__custom__title)
    previewFieldVisible = true

    val context = LocalContext.current
    val navController = LocalNavController.current
    val store by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val themes by UiCustomThemes.themes
    val shareFailed = stringRes(R.string.ui__custom__share_failed)
    val activeId by store.theme.uiCustomThemeId.observeAsState()
    var deleting by remember { mutableStateOf<UiCustomTheme?>(null) }

    LaunchedEffect(context) { withContext(Dispatchers.IO) { UiCustomThemes.ensureLoaded(context) } }

    var addMenuOpen by remember { mutableStateOf(false) }
    // 0 = nothing, 1 = added, 2 = already had it, 3 = not a theme file
    var importOutcome by remember { mutableStateOf(0) }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val imported = withContext(Dispatchers.IO) {
                    if (UiThemeShare.isThemeFile(context, uri)) UiThemeShare.import(context, uri) else null
                }
                if (imported == null) {
                    importOutcome = 3
                } else {
                    uiApplyCustomTheme(context, imported.theme.id)
                    importOutcome = if (imported.alreadyHad) 2 else 1
                }
            }
        }
    }

    actions {
        androidx.compose.foundation.layout.Box(modifier = Modifier.padding(horizontal = 12.dp)) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SaveGreen)
                    .clickable { addMenuOpen = true }
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    modifier = Modifier.size(18.dp),
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = Color.White,
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringRes(R.string.ui__custom__add), color = Color.White)
            }
            androidx.compose.material3.DropdownMenu(expanded = addMenuOpen, onDismissRequest = { addMenuOpen = false }) {
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(stringRes(R.string.ui__custom__new)) },
                    leadingIcon = { Icon(UiIcons.NewCircle, null, modifier = Modifier.size(22.dp)) },
                    onClick = {
                        addMenuOpen = false
                        navController.navigate(Routes.Settings.CustomThemeEditor(""))
                    },
                )
                androidx.compose.material3.DropdownMenuItem(
                    text = { Text(stringRes(R.string.ui__custom__add_storage)) },
                    leadingIcon = { Icon(UiIcons.ImportTray, null, modifier = Modifier.size(22.dp)) },
                    onClick = {
                        addMenuOpen = false
                        importLauncher.launch(arrayOf("*/*"))
                    },
                )
            }
        }
    }

    if (importOutcome != 0) {
        val info = when (importOutcome) {
            1 -> dev.patrickgold.florisboard.app.settings.advanced.ResultInfo(
                success = true,
                title = stringRes(R.string.ui__custom__import_added),
                line1 = stringRes(R.string.ui__custom__import_line),
            )
            2 -> dev.patrickgold.florisboard.app.settings.advanced.ResultInfo(
                success = true,
                title = stringRes(R.string.ui__custom__import_existed),
            )
            else -> dev.patrickgold.florisboard.app.settings.advanced.ResultInfo(
                success = false,
                title = stringRes(R.string.ui__custom__import_invalid),
            )
        }
        dev.patrickgold.florisboard.app.settings.advanced.ResultCardDialog(info) { importOutcome = 0 }
    }

    content {
        if (themes.isEmpty()) {
            Text(
                modifier = Modifier.padding(24.dp),
                text = stringRes(R.string.ui__custom__empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
                themes.chunked(3).forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        row.forEach { theme ->
                            CustomThemeCard(
                                theme = theme,
                                selected = theme.id == activeId,
                                onApply = { scope.launch { uiApplyCustomTheme(context, theme.id) } },
                                onShare = { scope.launch { shareCustomTheme(context, theme, shareFailed) } },
                                onEdit = { navController.navigate(Routes.Settings.CustomThemeEditor(theme.id)) },
                                onDelete = { deleting = theme },
                            )
                        }
                        repeat(3 - row.size) { Box(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        deleting?.let { theme ->
            AlertDialog(
                onDismissRequest = { deleting = null },
                title = { Text(stringRes(R.string.ui__custom__delete_title)) },
                text = { Text(stringRes(R.string.ui__custom__delete_text)) },
                confirmButton = {
                    TextButton(onClick = {
                        deleting = null
                        scope.launch {
                            withContext(Dispatchers.IO) { UiCustomThemes.delete(context, theme.id) }
                            if (activeId == theme.id) store.theme.uiCustomThemeId.set("")
                        }
                    }) { Text(stringRes(R.string.ui__custom__delete_ok)) }
                },
                dismissButton = {
                    TextButton(onClick = { deleting = null }) { Text(stringRes(R.string.action__cancel)) }
                },
            )
        }
    }
}

/** Makes [themeId] the active theme. Only one of the three kinds of themes (ready, picture, custom) is active at a time. */
suspend fun uiApplyCustomTheme(context: Context, themeId: String) {
    val store by FlorisPreferenceStore
    deleteThemeImages(context)
    store.theme.uiThemeIndex.set(-1)
    store.theme.uiThemeImagePath.set("")
    store.theme.uiCustomThemeId.set(themeId)
}

/** Opens the share sheet with a file that holds the theme (its pictures, letter color and name). */
private suspend fun shareCustomTheme(context: Context, theme: UiCustomTheme, failedMessage: String) {
    val file = withContext(Dispatchers.IO) { UiThemeShare.export(context, theme) }
    if (file == null) {
        Toast.makeText(context, failedMessage, Toast.LENGTH_LONG).show()
        return
    }
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider.file", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = UiThemeShare.MimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, null).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
        context.startActivity(chooser)
    }.onFailure { Toast.makeText(context, failedMessage, Toast.LENGTH_LONG).show() }
}

@Composable
private fun RowScope.CustomThemeCard(
    theme: UiCustomTheme,
    selected: Boolean,
    onApply: () -> Unit,
    onShare: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val background = rememberUiThemeImage(theme.images[UiCustomSlot.BACKGROUND].orEmpty())
    val letters = rememberUiThemeImage(theme.images[UiCustomSlot.LETTERS].orEmpty())
    val space = rememberUiThemeImage(theme.images[UiCustomSlot.SPACE].orEmpty())
    val enter = rememberUiThemeImage(theme.images[UiCustomSlot.ENTER].orEmpty())
    val keyColor = uiCustomKeyColor(theme.lightText)
    Column(modifier = Modifier.weight(1f).padding(4.dp)) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(12.dp))
            .background(uiCustomBackground(theme.lightText))
            .clickable(onClick = onApply),
    ) {
        background?.let {
            Image(
                modifier = Modifier.fillMaxSize(),
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
        }
        // A tiny keyboard row: letter key, space key, enter key
        Row(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            MiniKey(letters, keyColor, Modifier.weight(1f))
            MiniKey(space, keyColor, Modifier.weight(2f))
            MiniKey(enter, keyColor, Modifier.weight(1f))
        }
        if (selected) {
            Box(
                modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.size(44.dp),
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                )
            }
        }
    }
    // Three equal pills under the picture, always laid out from the right: share, edit, delete (whatever the app language is)
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            CardPill(Icons.Default.Share, stringRes(R.string.ui__custom__share), false, onShare, Modifier.weight(1f))
            CardPill(Icons.Default.Edit, stringRes(R.string.ui__custom__edit), false, onEdit, Modifier.weight(1f))
            CardPill(Icons.Default.Delete, stringRes(R.string.ui__custom__delete), true, onDelete, Modifier.weight(1f))
        }
    }
    if (theme.name.isNotBlank()) {
        Text(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            text = theme.name,
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    }
}


@Composable
private fun MiniKey(image: ImageBitmap?, color: Color, modifier: Modifier) {
    Box(modifier = modifier.height(16.dp).clip(RoundedCornerShape(5.dp)).background(color)) {
        image?.let {
            Image(
                modifier = Modifier.fillMaxSize(),
                bitmap = it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
            )
        }
    }
}

@Composable
private fun CardPill(
    icon: ImageVector,
    description: String,
    danger: Boolean,
    onClick: () -> Unit,
    modifier: Modifier,
) {
    val tint = if (danger) Color(0xFFE5504A) else MaterialTheme.colorScheme.onSurface
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(50))
            .background(if (danger) Color(0x1FE5504A) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            modifier = Modifier.size(16.dp),
            imageVector = icon,
            contentDescription = description,
            tint = tint,
        )
    }
}

private val CustomSlots = listOf(
    UiCustomSlot.BACKGROUND to R.string.ui__custom__slot_background,
    UiCustomSlot.LETTERS to R.string.ui__custom__slot_letters,
    UiCustomSlot.SYMBOLS to R.string.ui__custom__slot_symbols,
    UiCustomSlot.ENTER to R.string.ui__custom__slot_enter,
    UiCustomSlot.DELETE to R.string.ui__custom__slot_delete,
    UiCustomSlot.LANGUAGE to R.string.ui__custom__slot_language,
    UiCustomSlot.SPACE to R.string.ui__custom__slot_space,
    UiCustomSlot.SHIFT to R.string.ui__custom__slot_shift,
    UiCustomSlot.EDIT to R.string.ui__custom__slot_edit,
    UiCustomSlot.LOGO to R.string.ui__custom__slot_logo,
    UiCustomSlot.SUGGEST to R.string.ui__custom__slot_suggest,
)

/** Create or edit one custom theme ([id] empty = a new one). Nothing is written before the Save button is pressed. */
@Composable
fun UiCustomThemeEditorScreen(id: String) = FlorisScreen {
    title = stringRes(R.string.ui__custom__editor_title)
    previewFieldVisible = false

    val context = LocalContext.current
    val navController = LocalNavController.current
    val scope = rememberCoroutineScope()
    val themeId = remember(id) { if (id.isBlank()) UiCustomThemes.newId() else id }
    var base by remember(id) { mutableStateOf(UiCustomThemes.find(id) ?: UiCustomTheme(themeId)) }
    var images by remember(id) { mutableStateOf(base.images) }
    var lightText by remember(id) { mutableStateOf(base.lightText) }
    var name by remember(id) { mutableStateOf(base.name) }
    var pending by remember { mutableStateOf<UiCustomSlot?>(null) }
    var editBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    val invalidMessage = stringRes(R.string.ui__themes__invalid)
    val hasChanges = images != base.images || lightText != base.lightText || name.trim() != base.name

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        val slot = pending
        if (uri != null && slot != null) {
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) {
                    uiDecodeBitmap(context, uri, if (slot == UiCustomSlot.BACKGROUND) 1600 else 1200)
                }
                if (bitmap == null) {
                    Toast.makeText(context, invalidMessage, Toast.LENGTH_SHORT).show()
                } else {
                    editBitmap = bitmap
                }
            }
        }
    }

    fun commit(then: () -> Unit) {
        val theme = UiCustomTheme(themeId, images, lightText, name.trim())
        scope.launch {
            withContext(Dispatchers.IO) { UiCustomThemes.save(context, theme) }
            base = theme
            then()
        }
    }

    fun goBack() {
        if (hasChanges) showLeaveDialog = true else navController.popBackStack()
    }

    navigationIcon {
        FlorisIconButton(
            onClick = { goBack() },
            modifier = Modifier.autoMirrorForRtl(),
            icon = Icons.AutoMirrored.Filled.ArrowBack,
        )
    }

    actions {
        val saveColor = if (hasChanges) SaveGreen else MaterialTheme.colorScheme.surfaceVariant
        val saveTextColor = if (hasChanges) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .clip(RoundedCornerShape(50))
                .background(saveColor)
                .clickable(enabled = hasChanges) { commit { navController.popBackStack() } }
                .padding(horizontal = 20.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = stringRes(R.string.ui__keys__save), color = saveTextColor)
        }
    }

    BackHandler(enabled = hasChanges) { showLeaveDialog = true }

    content {
        val cardColor = LocalPrefCardColor.current ?: MaterialTheme.colorScheme.surface
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            // Name (optional; it is shown under the card and travels with a shared theme)
            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = name,
                onValueChange = { value -> name = value.filter { it != '\n' }.take(30) },
                singleLine = true,
                label = { Text(stringRes(R.string.ui__custom__name_label)) },
                shape = RoundedCornerShape(23.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            // Letter color
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(23.dp))
                    .background(cardColor)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    modifier = Modifier.weight(1f),
                    text = stringRes(R.string.ui__custom__text_color),
                    style = MaterialTheme.typography.bodyLarge,
                )
                ColorChip(Color.White, selected = lightText, description = stringRes(R.string.ui__custom__white)) {
                    lightText = true
                }
                Spacer(modifier = Modifier.width(10.dp))
                ColorChip(Color.Black, selected = !lightText, description = stringRes(R.string.ui__custom__black)) {
                    lightText = false
                }
            }
            Spacer(modifier = Modifier.height(13.dp))

            CustomSlots.forEachIndexed { i, (slot, titleRes) ->
                val shape = when (i) {
                    0 -> RoundedCornerShape(23.dp, 23.dp, 7.dp, 7.dp)
                    CustomSlots.lastIndex -> RoundedCornerShape(7.dp, 7.dp, 23.dp, 23.dp)
                    else -> RoundedCornerShape(7.dp)
                }
                SlotRow(
                    slot = slot,
                    lightText = lightText,
                    title = stringRes(titleRes),
                    path = images[slot],
                    shape = shape,
                    cardColor = cardColor,
                    onPick = {
                        pending = slot
                        launcher.launch(arrayOf("image/*"))
                    },
                    onRemove = { images = images - slot },
                )
            }
        }

        val editing = editBitmap
        val editingSlot = pending
        if (editing != null && editingSlot != null) {
            UiImageEditorDialog(
                bitmap = editing,
                aspect = uiSlotAspect(editingSlot),
                onCancel = { editBitmap = null },
                onDone = { edit ->
                    editBitmap = null
                    scope.launch {
                        val path = withContext(Dispatchers.IO) {
                            val out = uiRenderEdited(editing, edit, uiSlotAspect(editingSlot), uiSlotOutWidth(editingSlot))
                            UiCustomThemes.saveBitmap(context, out, themeId, editingSlot)
                        }
                        if (path == null) {
                            Toast.makeText(context, invalidMessage, Toast.LENGTH_SHORT).show()
                        } else {
                            images = images + (editingSlot to path)
                        }
                    }
                },
            )
        }

        if (showLeaveDialog) {
            AlertDialog(
                onDismissRequest = { showLeaveDialog = false },
                title = { Text(stringRes(R.string.ui__keys__leave_title)) },
                text = { Text(stringRes(R.string.ui__custom__leave_text)) },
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
                            navController.popBackStack()
                        }) { Text(stringRes(R.string.ui__keys__discard)) }
                        TextButton(onClick = { showLeaveDialog = false }) { Text(stringRes(R.string.action__cancel)) }
                    }
                },
            )
        }
    }
}

@Composable
private fun ColorChip(color: Color, selected: Boolean, description: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 3.dp else 1.dp,
                color = if (selected) SaveGreen else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) {
            Icon(
                modifier = Modifier.size(18.dp),
                imageVector = Icons.Default.Check,
                contentDescription = description,
                tint = if (color == Color.White) Color.Black else Color.White,
            )
        }
    }
}

@Composable
private fun SlotRow(
    slot: UiCustomSlot,
    lightText: Boolean,
    title: String,
    path: String?,
    shape: RoundedCornerShape,
    cardColor: Color,
    onPick: () -> Unit,
    onRemove: () -> Unit,
) {
    val bitmap = rememberUiThemeImage(path.orEmpty())
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(cardColor)
            .clickable(onClick = onPick)
            .padding(horizontal = 14.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SlotPreview(slot = slot, bitmap = bitmap, lightText = lightText)
        Column(modifier = Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringRes(if (path != null) R.string.ui__custom__picked else R.string.ui__custom__none),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (path != null) {
            Text(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .clickable(onClick = onRemove)
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                text = stringRes(R.string.ui__custom__remove),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
            )
        } else {
            Text(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(SaveGreen)
                    .clickable(onClick = onPick)
                    .padding(horizontal = 14.dp, vertical = 5.dp),
                text = stringRes(R.string.ui__custom__choose),
                style = MaterialTheme.typography.labelMedium,
                color = Color.White,
            )
        }
    }
}

/**
 * The key (or the keyboard background) of a slot drawn small, with the chosen picture covering it and its symbol on
 * top, so that the result can be seen before the theme is saved.
 */
@Composable
private fun SlotPreview(slot: UiCustomSlot, bitmap: ImageBitmap?, lightText: Boolean) {
    val ink = if (lightText) Color.White else Color.Black
    Box(modifier = Modifier.size(width = 104.dp, height = 68.dp), contentAlignment = Alignment.Center) {
        if (slot == UiCustomSlot.BACKGROUND) {
            Box(
                modifier = Modifier
                    .size(width = 96.dp, height = 64.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(uiCustomBackground(lightText)),
            ) {
                if (bitmap != null) {
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        bitmap = bitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                    )
                }
                Column(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    repeat(3) {
                        Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            repeat(5) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(ink.copy(alpha = 0.28f)),
                                )
                            }
                        }
                    }
                }
            }
            return@Box
        }
        val (width, height) = when (slot) {
            UiCustomSlot.LETTERS -> 46.dp to 62.dp
            UiCustomSlot.SPACE -> 100.dp to 40.dp
            UiCustomSlot.EDIT -> 72.dp to 56.dp
            UiCustomSlot.ENTER -> 62.dp to 52.dp
            else -> 56.dp to 56.dp
        }
        val keyColor = if (slot == UiCustomSlot.ENTER) Color(0xFF2FB36A) else uiCustomKeyColor(lightText)
        Box(
            modifier = Modifier
                .size(width, height)
                .clip(RoundedCornerShape(10.dp))
                .background(keyColor),
            contentAlignment = Alignment.Center,
        ) {
            if (bitmap != null) {
                Image(
                    modifier = Modifier.fillMaxSize(),
                    bitmap = bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                )
            }
            when (slot) {
                UiCustomSlot.LETTERS -> Text(text = "ب", color = ink, style = MaterialTheme.typography.titleLarge)
                UiCustomSlot.SYMBOLS -> Text(text = "؟١٢٣", color = ink, style = MaterialTheme.typography.labelLarge)
                else -> {
                    val icon: ImageVector = when (slot) {
                        UiCustomSlot.ENTER -> Icons.AutoMirrored.Filled.KeyboardReturn
                        UiCustomSlot.DELETE -> Icons.AutoMirrored.Outlined.Backspace
                        UiCustomSlot.LANGUAGE -> Icons.Default.Language
                        UiCustomSlot.SPACE -> Icons.Default.SpaceBar
                        UiCustomSlot.SHIFT -> Icons.Default.ArrowUpward
                        UiCustomSlot.EDIT -> UiIcons.Copy
                        UiCustomSlot.LOGO -> Icons.Default.Apps
                        else -> Icons.Default.Spellcheck
                    }
                    Icon(modifier = Modifier.size(24.dp), imageVector = icon, contentDescription = null, tint = ink)
                }
            }
        }
    }
}
