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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import dev.patrickgold.jetpref.datastore.ui.UiSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import dev.patrickgold.florisboard.ime.uikb.UiCustomSlot
import dev.patrickgold.florisboard.ime.uikb.rememberUiThemeImage
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.uikb.UiThemeDef
import dev.patrickgold.florisboard.ime.uikb.UiThemeDisplayOrder
import dev.patrickgold.florisboard.ime.uikb.UiThemes
import dev.patrickgold.florisboard.ime.uikb.uiThemeBrush
import dev.patrickgold.florisboard.ime.uikb.uiThemeTextColor
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.florisboard.lib.compose.stringRes
import java.io.File

private const val ThemeDirName = "ui_theme"
private const val MaxImageSide = 1600

internal fun deleteThemeImages(context: Context) {
    File(context.filesDir, ThemeDirName).listFiles()?.forEach { it.delete() }
}

/** Stores an already edited background picture in the private app storage (older pictures are removed). */
private fun saveThemeBitmap(context: Context, bitmap: Bitmap): String? {
    return try {
        val dir = File(context.filesDir, ThemeDirName).apply { mkdirs() }
        val target = File(dir, "bg_${System.currentTimeMillis()}.jpg")
        target.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 90, it) }
        // Remove older pictures only once the new one is safely written
        dir.listFiles()?.filter { it != target }?.forEach { it.delete() }
        target.absolutePath
    } catch (e: Throwable) {
        null
    }
}

/** The "Themes" section of the appearance settings. */
@Composable
fun UiThemesSettings() {
    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val index by prefs.theme.uiThemeIndex.observeAsState()
    val imagePath by prefs.theme.uiThemeImagePath.observeAsState()
    val customId by prefs.theme.uiCustomThemeId.observeAsState()
    val hasImage = index < 0 && imagePath.isNotBlank() && File(imagePath).exists()
    val invalidMessage = stringRes(R.string.ui__themes__invalid)
    var editBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                val bitmap = withContext(Dispatchers.IO) { uiDecodeBitmap(context, uri, MaxImageSide) }
                if (bitmap == null) {
                    Toast.makeText(context, invalidMessage, Toast.LENGTH_SHORT).show()
                } else {
                    editBitmap = bitmap
                }
            }
        }
    }

    val editing = editBitmap
    if (editing != null) {
        UiImageEditorDialog(
            bitmap = editing,
            aspect = uiSlotAspect(UiCustomSlot.BACKGROUND),
            onCancel = { editBitmap = null },
            onDone = { edit ->
                editBitmap = null
                scope.launch {
                    val path = withContext(Dispatchers.IO) {
                        val out = uiRenderEdited(editing, edit, uiSlotAspect(UiCustomSlot.BACKGROUND), uiSlotOutWidth(UiCustomSlot.BACKGROUND))
                        saveThemeBitmap(context, out)
                    }
                    if (path == null) {
                        Toast.makeText(context, invalidMessage, Toast.LENGTH_SHORT).show()
                    } else {
                        prefs.theme.uiCustomThemeId.set("")
                        prefs.theme.uiThemeIndex.set(-1)
                        prefs.theme.uiThemeImagePath.set(path)
                    }
                }
            },
        )
    }

    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(24.dp),
                imageVector = Icons.Default.Palette,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                modifier = Modifier.padding(start = 16.dp),
                text = stringRes(R.string.ui__themes__title),
                style = MaterialTheme.typography.bodyLarge,
            )
        }

        val cardColor = LocalPrefCardColor.current ?: MaterialTheme.colorScheme.surface
        val blur by prefs.theme.uiThemeBlur.observeAsState()
        val dim by prefs.theme.uiThemeKeyDim.observeAsState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(23.dp))
                .background(cardColor)
                .padding(vertical = 8.dp),
        ) {
            SectionLabel(stringRes(R.string.ui__themes__pick_image))
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
            ThemeCard(
                modifier = Modifier
                    .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp))
                    .clickable { launcher.launch(arrayOf("image/*")) },
                selected = hasImage,
                checkColor = Color.White,
            ) {
                if (!hasImage) {
                    // Faded picture behind the icon and the label (shown at 40%)
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        painter = androidx.compose.ui.res.painterResource(R.drawable.ui_theme_pick_bg),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alpha = 0.4f,
                    )
                }
                if (hasImage) {
                    val thumb = rememberUiThemeImage(imagePath)
                    if (thumb != null) {
                        Image(
                            modifier = Modifier.fillMaxSize(),
                            bitmap = thumb,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            modifier = Modifier.size(28.dp),
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = stringRes(R.string.ui__themes__picture),
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
                Column(modifier = Modifier.weight(2f).padding(horizontal = 8.dp)) {
                    if (hasImage) {
                        ThemeSlider(
                            label = stringRes(R.string.ui__themes__blur),
                            saved = blur,
                            onFinished = { value -> scope.launch { prefs.theme.uiThemeBlur.set(value) } },
                        )
                        ThemeSlider(
                            label = stringRes(R.string.ui__themes__key_dim),
                            saved = dim,
                            onFinished = { value -> scope.launch { prefs.theme.uiThemeKeyDim.set(value) } },
                        )
                    }
                }
            }
        }

        SectionLabel(stringRes(R.string.ui__themes__ready))
        UiThemeDisplayOrder.chunked(3).forEach { row ->
            CardsRow {
                row.forEach { themeIndex ->
                    ThemePreviewCard(
                        def = UiThemes[themeIndex],
                        selected = index == themeIndex,
                        onClick = {
                            deleteThemeImages(context)
                            scope.launch {
                                prefs.theme.uiCustomThemeId.set("")
                                prefs.theme.uiThemeIndex.set(themeIndex)
                                prefs.theme.uiThemeImagePath.set("")
                            }
                        },
                    )
                }
                repeat(3 - row.size) { Box(modifier = Modifier.weight(1f)) }
            }
        }

        OutlinedButton(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            onClick = {
                deleteThemeImages(context)
                scope.launch {
                    prefs.theme.uiCustomThemeId.set("")
                    prefs.theme.uiThemeIndex.set(-1)
                    prefs.theme.uiThemeImagePath.set("")
                }
            },
            enabled = index >= 0 || imagePath.isNotBlank() || customId.isNotBlank(),
            shape = RoundedCornerShape(50),
        ) { Text(stringRes(R.string.ui__themes__cancel)) }
    }
}

/** A labeled 0..100 slider that saves its value when the finger is lifted. */
@Composable
private fun ThemeSlider(label: String, saved: Int, onFinished: (Int) -> Unit) {
    var slider by remember { mutableFloatStateOf(saved.toFloat()) }
    // Follows the saved value (for example after a restore), but not while the finger moves the slider
    LaunchedEffect(saved) { slider = saved.toFloat() }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "${slider.toInt()}%",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
        )
    }
    UiSlider(
        modifier = Modifier.fillMaxWidth(),
        value = slider,
        onValueChange = { slider = it },
        onValueChangeFinished = { onFinished(slider.toInt()) },
        valueRange = 0f..100f,
    )
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun CardsRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        content = content,
    )
}

/** One card of the grid; every card (picture or ready-made theme) uses this, so all have the same size. */
@Composable
private fun RowScope.ThemeCard(
    modifier: Modifier = Modifier,
    selected: Boolean,
    checkColor: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .padding(4.dp)
            .aspectRatio(1.1f)
            .clip(RoundedCornerShape(12.dp))
            .then(modifier),
    ) {
        content()
        if (selected) {
            Box(
                modifier = Modifier.matchParentSize().background(Color.Black.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    modifier = Modifier.size(44.dp),
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = checkColor,
                )
            }
        }
    }
}

@Composable
private fun RowScope.ThemePreviewCard(def: UiThemeDef, selected: Boolean, onClick: () -> Unit) {
    ThemeCard(
        modifier = (
            if (def.gradient != null) Modifier.background(uiThemeBrush(def.gradient)) else Modifier.background(def.background)
        ).clickable(onClick = onClick),
        selected = selected,
        checkColor = uiThemeTextColor(def.background),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
                .size(14.dp)
                .clip(CircleShape)
                .background(def.accent),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = 10.dp)
                .aspectRatio(8f)
                .clip(RoundedCornerShape(50))
                .background(def.key),
        )
    }
}
