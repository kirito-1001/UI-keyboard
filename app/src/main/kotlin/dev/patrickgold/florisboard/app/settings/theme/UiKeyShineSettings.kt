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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.jetpref.datastore.model.observeAsState
import dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor
import kotlinx.coroutines.launch
import org.florisboard.lib.compose.stringRes

/**
 * The "Key shine" section of the appearance settings: a switch for the glossy rim and corner glow of the keys and a
 * slider for its strength (shown while the switch is on).
 */
@Composable
fun UiKeyShineSettings() {
    val prefs by FlorisPreferenceStore
    val scope = rememberCoroutineScope()
    val on by prefs.theme.uiKeyShine.observeAsState()
    val strength by prefs.theme.uiKeyShineStrength.observeAsState()
    var slider by remember { mutableFloatStateOf(strength.toFloat()) }
    // Follows the saved value (for example after a restore), but not while the finger moves the slider
    LaunchedEffect(strength) { slider = strength.toFloat() }

    val cardColor = LocalPrefCardColor.current ?: MaterialTheme.colorScheme.surface
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(cardColor)
            .padding(vertical = 16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringRes(R.string.ui__shine__title),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringRes(R.string.ui__shine__summary),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = on,
                onCheckedChange = { checked -> scope.launch { prefs.theme.uiKeyShine.set(checked) } },
            )
        }
        if (on) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringRes(R.string.ui__shine__strength),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "${slider.toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Slider(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                value = slider,
                onValueChange = { slider = it },
                onValueChangeFinished = { scope.launch { prefs.theme.uiKeyShineStrength.set(slider.toInt()) } },
                valueRange = 0f..100f,
            )
        }
    }
}
