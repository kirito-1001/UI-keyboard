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

package dev.patrickgold.florisboard.app.settings.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.luminance
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.patrickgold.florisboard.ime.theme.ThemeExtension
import dev.patrickgold.florisboard.ime.uikb.uiString
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.extensionManager
import dev.patrickgold.florisboard.ime.uikb.UiIcons
import dev.patrickgold.florisboard.ime.theme.ThemeExtensionComponent
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.florisboard.lib.ext.ExtensionComponentName
import dev.patrickgold.florisboard.lib.observeAsNonNullState
import dev.patrickgold.florisboard.themeManager
import dev.patrickgold.jetpref.datastore.model.observeAsState
import org.florisboard.lib.compose.stringRes
import kotlinx.coroutines.launch

enum class ThemeManagerScreenAction(val id: String) {
    SELECT_DAY("select-day"),
    SELECT_NIGHT("select-night");
}

@Composable
fun ThemeManagerScreen(action: ThemeManagerScreenAction?) = FlorisScreen {
    title = stringRes(when (action) {
        ThemeManagerScreenAction.SELECT_DAY -> R.string.settings__theme_manager__title_day
        ThemeManagerScreenAction.SELECT_NIGHT -> R.string.settings__theme_manager__title_night
        else -> error("Theme manager screen action must not be null")
    })
    previewFieldVisible = true

    val prefs by FlorisPreferenceStore
    val context = LocalContext.current
    val extensionManager by context.extensionManager()
    val themeManager by context.themeManager()
    val scope = rememberCoroutineScope()

    val indexedThemeExtensions by extensionManager.themes.observeAsNonNullState()
    val extGroupedThemes = remember(indexedThemeExtensions) {
        buildMap<String, List<ThemeExtensionComponent>> {
            for (ext in indexedThemeExtensions) {
                put(ext.meta.id, ext.themes)
            }
        }.mapValues { (_, configs) -> configs.sortedBy { it.label } }
    }

    fun getThemeIdPref() = when (action) {
        ThemeManagerScreenAction.SELECT_DAY -> prefs.theme.dayThemeId
        ThemeManagerScreenAction.SELECT_NIGHT -> prefs.theme.nightThemeId
    }

    fun setTheme(extId: String, componentId: String) {
        val extComponentName = ExtensionComponentName(extId, componentId)
        when (action) {
            ThemeManagerScreenAction.SELECT_DAY,
            ThemeManagerScreenAction.SELECT_NIGHT -> scope.launch {
                getThemeIdPref().set(extComponentName)
            }
        }
    }

    val activeThemeId by when (action) {
        ThemeManagerScreenAction.SELECT_DAY,
        ThemeManagerScreenAction.SELECT_NIGHT -> getThemeIdPref().observeAsState()
    }

    content {
        DisposableEffect(activeThemeId) {
            themeManager.previewThemeId.value = activeThemeId
            onDispose {
                themeManager.previewThemeId.value = null
            }
        }
        val darkPage = MaterialTheme.colorScheme.background.luminance() < 0.5f
        val groupColor = if (darkPage) Color(0xFF1E1E1E) else Color(0xFFF8F8FA)
        val themeGroups = extGroupedThemes.mapNotNull { (id, configs) ->
            (extensionManager.getExtensionById(id) as? ThemeExtension)?.let { Triple(id, it, configs) }
        }
        for ((extensionId, ext, configs) in themeGroups) key(extensionId) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
                    .background(groupColor, RoundedCornerShape(23.dp))
                    .padding(12.dp),
            ) {
                Text(
                    text = if (extensionId.endsWith(".my")) "UI keyboard theme (Material You)" else "UI keyboard theme",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 4.dp, end = 4.dp, bottom = 10.dp),
                )
                for (rowConfigs in configs.chunked(3)) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        for (config in rowConfigs) key(extensionId, config.id) {
                            val palette = remember(extensionId, config.id) {
                                uiThemePalette(context, ext, config)
                            }
                            ThemeChoiceCard(
                                modifier = Modifier.weight(1f),
                                palette = palette,
                                selected = activeThemeId.extensionId == extensionId &&
                                    activeThemeId.componentId == config.id,
                                onClick = { setTheme(extensionId, config.id) },
                            )
                        }
                        repeat(3 - rowConfigs.size) { Box(Modifier.weight(1f)) }
                    }
                }
            }
        }
    }
}

private val SelectGreen = Color(0xFF2FB36A)

/**
 * One theme as a small card that previews some keys of the keyboard in the theme's own colors (three keys with the
 * logo glyph, the space key and the enter key). Under it a sun (day) or a moon (night) shows what the screen picks.
 */
@Composable
private fun ThemeChoiceCard(
    modifier: Modifier,
    palette: UiThemePalette,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(modifier = modifier.clickable(onClick = onClick), horizontalAlignment = Alignment.CenterHorizontally) {
        // The card is always drawn left to right, like the keyboard itself (space on the left, enter on the right)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .background(palette.window, RoundedCornerShape(14.dp))
                .border(
                    if (selected) BorderStroke(2.5.dp, SelectGreen) else BorderStroke(1.dp, Color(0x22000000)),
                    RoundedCornerShape(14.dp),
                )
                .padding(6.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    repeat(3) { MiniKey(Modifier.weight(1f), palette, MiniKind.LETTER, UiIcons.KeyGlyph) }
                }
                Row(modifier = Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    MiniKey(Modifier.weight(2.2f), palette, MiniKind.SPACE, UiIcons.SpaceGlyph)
                    MiniKey(Modifier.weight(1f), palette, MiniKind.ENTER, UiIcons.EnterGlyph)
                }
            }
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 5.dp, y = (-5).dp)
                        .size(18.dp)
                        .background(SelectGreen, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }
        }
        // A sun under a light card, a moon under a dark one
        Icon(
            imageVector = if (palette.window.luminance() < 0.5f) Icons.Default.DarkMode else Icons.Default.LightMode,
            contentDescription = null,
            tint = if (selected) SelectGreen else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp).size(20.dp),
        )
    }
}

private enum class MiniKind { LETTER, SPACE, ENTER }

/**
 * A small key with a glyph. Themes with "no borders" draw the letter and enter keys without any background (only the
 * glyph) and keep the background of the space key.
 */
@Composable
private fun MiniKey(
    modifier: Modifier,
    palette: UiThemePalette,
    kind: MiniKind,
    glyph: ImageVector,
) {
    val flat = palette.flat
    val shape = RoundedCornerShape(5.dp)
    val color = when {
        flat && kind != MiniKind.SPACE -> Color.Transparent
        kind == MiniKind.SPACE -> palette.space
        else -> palette.key
    }
    Box(modifier = modifier.fillMaxHeight(), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .let { if (color.alpha < 0.05f) it else it.shadow(1.dp, shape) }
                .background(color, shape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = glyph,
                contentDescription = null,
                tint = palette.keyText,
                modifier = Modifier.size(if (kind == MiniKind.LETTER) 18.dp else 16.dp),
            )
        }
    }
}
