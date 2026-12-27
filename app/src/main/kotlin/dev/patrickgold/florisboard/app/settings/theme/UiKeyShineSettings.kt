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

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import dev.patrickgold.jetpref.datastore.ui.UiSlider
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.uikb.UiShineMulti
import dev.patrickgold.florisboard.ime.uikb.uiKeyShineColorOf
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
    val colorChoice by prefs.theme.uiKeyShineColor.observeAsState()
    val rim by prefs.theme.uiKeyShineRim.observeAsState()
    var slider by remember { mutableFloatStateOf(strength.toFloat()) }
    var rimSlider by remember { mutableFloatStateOf(rim.toFloat()) }
    // Follows the saved value (for example after a restore), but not while the finger moves the slider
    LaunchedEffect(strength) { slider = strength.toFloat() }
    LaunchedEffect(rim) { rimSlider = rim.toFloat() }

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
            UiSlider(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                value = slider,
                onValueChange = { slider = it },
                onValueChangeFinished = { scope.launch { prefs.theme.uiKeyShineStrength.set(slider.toInt()) } },
                valueRange = 0f..100f,
            )
            Row(
                modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = stringRes(R.string.ui__shine__rim),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Text(
                    text = "${rimSlider.toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            UiSlider(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                value = rimSlider,
                onValueChange = { rimSlider = it },
                onValueChangeFinished = { scope.launch { prefs.theme.uiKeyShineRim.set(rimSlider.toInt()) } },
                valueRange = 0f..100f,
            )
            Text(
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                text = stringRes(R.string.ui__shine__color),
                style = MaterialTheme.typography.bodyMedium,
            )
            val choices = listOf(
                0 to R.string.ui__shine__auto,
                1 to R.string.ui__shine__sky,
                2 to R.string.ui__shine__black,
                3 to R.string.ui__shine__white,
                4 to R.string.ui__shine__gold,
                5 to R.string.ui__shine__copper,
                6 to R.string.ui__shine__crimson,
                UiShineMulti to R.string.ui__shine__multi,
            )
            for (line in choices.chunked(4)) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    for ((choice, label) in line) {
                        Column(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { scope.launch { prefs.theme.uiKeyShineColor.set(choice) } }
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            val selected = colorChoice == choice
                            val fill = uiKeyShineColorOf(choice)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (choice == UiShineMulti) {
                                            // Multicolor: a rainbow around the circle
                                            Brush.sweepGradient(
                                                listOf(
                                                    Color(0xFFFF4FA3),
                                                    Color(0xFFFF9A3C),
                                                    Color(0xFFFFE23C),
                                                    Color(0xFF5CE65C),
                                                    Color(0xFF3CC8FF),
                                                    Color(0xFF8A5CFF),
                                                    Color(0xFFFF4FA3),
                                                ),
                                            )
                                        } else if (fill == Color.Unspecified) {
                                            // Automatic: half black, half white
                                            Brush.horizontalGradient(
                                                0f to Color.Black,
                                                0.5f to Color.Black,
                                                0.5f to Color.White,
                                                1f to Color.White,
                                            )
                                        } else {
                                            Brush.horizontalGradient(0f to fill, 1f to fill)
                                        },
                                    )
                                    .border(
                                        BorderStroke(
                                            if (selected) 3.dp else 1.dp,
                                            if (selected) Color(0xFF2FB36A) else MaterialTheme.colorScheme.outline,
                                        ),
                                        CircleShape,
                                    ),
                            )
                            Text(
                                modifier = Modifier.padding(top = 4.dp),
                                text = stringRes(label),
                                style = MaterialTheme.typography.labelMedium,
                            )
                        }
                    }
                }
            }
        }
    }
}
