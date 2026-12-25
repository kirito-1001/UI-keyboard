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

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.editorInstance
import dev.patrickgold.florisboard.ime.keyboard.FlorisImeSizing
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import org.florisboard.lib.snygg.ui.SnyggBox
import org.florisboard.lib.snygg.ui.SnyggText

/**
 * The panel opened by the "Cards and passkeys" action (after the fingerprint / screen lock check). It lists the saved
 * cards and website logins in two tabs; tapping a value types it into the field (without using the clipboard).
 * Adding, editing and deleting is done in Settings.
 */
@Composable
fun VaultPanel(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val editorInstance by context.editorInstance()
    var tab by remember { mutableIntStateOf(0) }
    val prefs by dev.patrickgold.florisboard.app.FlorisPreferenceStore

    // Closing the panel (or the keyboard) locks the data again
    DisposableEffect(Unit) {
        onDispose { UiVault.lockIme() }
    }

    val cards = vaultCardViews(UiVault.data.cards)
    val logins = vaultLoginViews(UiVault.data.logins)
    val entries = if (tab == 0) cards else logins

    val label: @Composable (String, Boolean) -> Unit = { text, _ ->
        SnyggText(elementName = FlorisImeUi.SmartbarCandidateWordText.elementName, text = text)
    }

    SnyggBox(
        elementName = FlorisImeUi.SmartbarActionsOverflow.elementName,
        modifier = modifier
            .fillMaxWidth()
            .height(FlorisImeSizing.keyboardUiHeight()),
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(start = 8.dp, top = 4.dp, end = 8.dp, bottom = 8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(31.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TabButton(uiString(R.string.ui__vault__tab_cards), UiIcons.Cards, tab == 0, Modifier.weight(1f), label) { tab = 0 }
                TabButton(uiString(R.string.ui__vault__tab_logins), UiIcons.Key, tab == 1, Modifier.weight(1f), label) { tab = 1 }
                // Countdown until the fingerprint is asked again, settings (opens the cards section) and back
                LockCountdown()
                RoundButton(UiIcons.Gear) {
                    dev.patrickgold.florisboard.FlorisImeService.launchSettings("ui://florisboard/settings/vault")
                }
                RoundButton(Icons.AutoMirrored.Filled.ArrowForward) {
                    UiPanelState.panel = UiPanel.NONE
                }
            }
            Box(modifier = Modifier.fillMaxSize().padding(top = 6.dp)) {
                if (UiVault.unreadable) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        label(uiString(R.string.ui__vault__unreadable), false)
                    }
                } else if (entries.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        label(uiString(R.string.ui__vault__empty), false)
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(0.dp)) {
                        items(entries, key = { it.id }) { entry ->
                            VaultEntryCard(
                                entry = entry,
                                label = label,
                                onField = { value ->
                                    UiVault.lastInsertAt = android.os.SystemClock.uptimeMillis()
                                    // No automatic space before the value (it would break a password or a number)
                                    editorInstance.phantomSpace.setInactive()
                                    editorInstance.commitText(value)
                                },
                                onCardNumber = { id ->
                                    val card = UiVault.data.cards.firstOrNull { it.id == id }
                                    if (card != null) {
                                        UiVault.lastInsertAt = android.os.SystemClock.uptimeMillis()
                                        editorInstance.phantomSpace.setInactive()
                                        editorInstance.commitText(card.number)
                                        if (prefs.smartbar.uiVaultAutoFill.get()) {
                                            UiCardFill.start(
                                                info = editorInstance.activeInfo,
                                                expiry = card.expiry,
                                                holder = card.holder,
                                                fallback = prefs.smartbar.uiVaultFillFallback.get(),
                                            )
                                        }
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(
    text: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    label: @Composable (String, Boolean) -> Unit,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .height(25.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) Color(0xFF43D17A).copy(alpha = 0.6f) else Color.Gray.copy(alpha = 0.3f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            androidx.compose.material3.Icon(
                icon,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp),
            )
            label(text, selected)
        }
    }
}

@Composable
private fun RoundButton(icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(28.dp)
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(Color(0xFF4A4D50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        androidx.compose.material3.Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

/**
 * Round countdown: the seconds left until the fingerprint / screen lock is asked again (the "unlock duration").
 * A ring shrinks with the time (green, orange and red in the last 5 seconds), the number slides up at every second and
 * the circle pulses gently in the last seconds. At 0 it turns grey (the next use asks the fingerprint again).
 */
@Composable
private fun LockCountdown() {
    var remaining by remember { mutableLongStateOf(UiVault.lockRemainingMs()) }
    LaunchedEffect(Unit) {
        while (true) {
            remaining = UiVault.lockRemainingMs()
            delay(100)
        }
    }
    val total = (UiVault.lockSeconds() * 1000L).coerceAtLeast(1000L)
    val seconds = ((remaining + 999L) / 1000L).toInt()
    val expired = remaining <= 0L
    val urgent = !expired && seconds <= 5
    val ringColor = when {
        expired -> Color(0xFF8A8D90)
        urgent -> Color(0xFFE5484D)
        seconds * 1000L < total / 2 -> Color(0xFFF5A524)
        else -> Color(0xFF43D17A)
    }
    // Gentle pulse in the last seconds (only runs while urgent, so nothing animates the rest of the time)
    val pulse = if (urgent) {
        val transition = rememberInfiniteTransition(label = "lockPulse")
        val value by transition.animateFloat(
            initialValue = 1f,
            targetValue = 1.12f,
            animationSpec = infiniteRepeatable(tween(450, easing = LinearEasing), RepeatMode.Reverse),
            label = "lockPulseValue",
        )
        value
    } else 1f
    val fraction = (remaining.toFloat() / total.toFloat()).coerceIn(0f, 1f)
    Box(
        modifier = Modifier
            .size(28.dp)
            .scale(pulse)
            .clip(CircleShape)
            .background(Color(0xFF4A4D50)),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = 2.5.dp.toPx()
            val inset = stroke / 2f
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(
                color = Color.White.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke),
            )
            if (fraction > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * fraction,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
        }
        if (expired) {
            // Small padlock drawn by hand (the extended icon set is not part of the app)
            Canvas(modifier = Modifier.size(12.dp)) {
                val c = Color.White.copy(alpha = 0.8f)
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = c,
                    topLeft = Offset(w * 0.12f, h * 0.45f),
                    size = Size(w * 0.76f, h * 0.5f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.12f),
                )
                drawArc(
                    color = c,
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(w * 0.28f, h * 0.08f),
                    size = Size(w * 0.44f, h * 0.7f),
                    style = Stroke(width = w * 0.13f),
                )
            }
        } else AnimatedContent(
            targetState = seconds,
            transitionSpec = {
                (slideInVertically(tween(220)) { it } + fadeIn(tween(220)))
                    .togetherWith(slideOutVertically(tween(220)) { -it } + fadeOut(tween(150)))
                    .using(SizeTransform(clip = false))
            },
            label = "lockSeconds",
        ) { value ->
            Text(
                text = value.toString(),
                color = Color.White,
                style = TextStyle(fontSize = if (value >= 100) 8.sp else if (value >= 10) 10.sp else 12.sp, fontWeight = FontWeight.Bold),
            )
        }
    }
}
