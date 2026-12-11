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

package dev.patrickgold.florisboard.app.settings.advanced

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.ime.uikb.UiVault
import dev.patrickgold.florisboard.ime.uikb.UiVaultAuthActivity
import dev.patrickgold.jetpref.datastore.ui.LocalPrefCardColor
import org.florisboard.lib.compose.stringRes

/**
 * Returns a function which runs its action after the wallet was opened with the fingerprint / screen lock.
 * The action must read what it needs and then call [UiVault.lockSettings].
 */
@Composable
internal fun rememberWalletGate(): (() -> Unit) -> Unit {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<(() -> Unit)?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val action = pending
        pending = null
        if (action != null && UiVault.settingsUnlocked) action()
    }
    return remember<(() -> Unit) -> Unit> {
        { onOpen ->
            if (UiVault.settingsUnlocked) {
                onOpen()
            } else if (UiVault.checkedRecently()) {
                UiVault.unlock(context, "settings")
                onOpen()
            } else {
                pending = onOpen
                runCatching {
                    launcher.launch(
                        Intent(context, UiVaultAuthActivity::class.java)
                            .putExtra(UiVaultAuthActivity.EXTRA_TARGET, "settings")
                    )
                }.onFailure { pending = null }
            }
        }
    }
}

/** A titled group of option cards: the first card has big top corners, the last big bottom corners (like the other settings). */
@Composable
internal fun OptionCardGroup(title: String, items: List<@Composable () -> Unit>) {
    val card = LocalPrefCardColor.current ?: MaterialTheme.colorScheme.surface
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 6.dp),
        )
        val big = 23.dp
        val small = 7.dp
        items.forEachIndexed { i, item ->
            val first = i == 0
            val last = i == items.size - 1
            val shape = RoundedCornerShape(
                topStart = if (first) big else small,
                topEnd = if (first) big else small,
                bottomStart = if (last) big else small,
                bottomEnd = if (last) big else small,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = if (last) 0.dp else 3.dp)
                    .clip(shape)
                    .background(card),
            ) { item() }
        }
    }
}

/**
 * Asks for the password of a backup file. With [confirm] the password is typed twice (creating a backup, at least
 * 6 characters), otherwise once (opening a backup; [wrong] shows the error).
 */
@Composable
internal fun BackupPasswordDialog(
    confirm: Boolean,
    wrong: Boolean,
    busy: Boolean,
    onDismiss: () -> Unit,
    onOk: (String) -> Unit,
) {
    var pass1 by remember { mutableStateOf("") }
    var pass2 by remember { mutableStateOf("") }
    val tooShort = confirm && pass1.length < 6
    val mismatch = confirm && pass1 != pass2
    AlertDialog(
        onDismissRequest = { if (!busy) onDismiss() },
        properties = androidx.compose.ui.window.DialogProperties(securePolicy = androidx.compose.ui.window.SecureFlagPolicy.SecureOn),
        title = { Text(stringRes(R.string.ui__backup__password_title)) },
        text = {
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp)) {
                if (confirm) {
                    Text(stringRes(R.string.ui__backup__password_note), style = MaterialTheme.typography.bodyMedium)
                }
                OutlinedTextField(
                    pass1, { pass1 = it },
                    label = { Text(stringRes(R.string.ui__backup__password)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                )
                if (confirm) {
                    OutlinedTextField(
                        pass2, { pass2 = it },
                        label = { Text(stringRes(R.string.ui__backup__password_again)) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                    )
                    if (pass1.isNotEmpty() && tooShort) {
                        Text(stringRes(R.string.ui__backup__too_short), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else if (pass2.isNotEmpty() && mismatch) {
                        Text(stringRes(R.string.ui__backup__mismatch), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                } else if (wrong) {
                    Text(stringRes(R.string.ui__backup__wrong), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !busy && pass1.isNotEmpty() && !tooShort && !mismatch,
                onClick = { onOk(pass1) },
            ) { Text(stringRes(R.string.ui__backup__close)) }
        },
        dismissButton = {
            TextButton(enabled = !busy, onClick = onDismiss) { Text(stringRes(R.string.ui__vault__cancel)) }
        },
    )
}

/** What a result card shows: [closeScreen] leaves the screen after the card was closed (used after a success). */
internal class ResultInfo(
    val success: Boolean,
    val title: String,
    val line1: String? = null,
    val line2: String? = null,
    val closeScreen: Boolean = false,
)

/**
 * The result of a backup or a restore as a soft coloured card with a big ring (check mark for a success, cross for
 * a failure), partly cut at the bottom-left corner. All strokes have round ends and corners.
 */
@Composable
internal fun ResultCardDialog(info: ResultInfo, onDismiss: () -> Unit) {
    val background = if (info.success) Color(0xFFDDF8E2) else Color(0xFFFDE3E1)
    val accent = if (info.success) Color(0xFF35D06A) else Color(0xFFE5504A)
    val ink = Color(0xFF111111)
    AlertDialog(
        onDismissRequest = onDismiss,
        text = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 150.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(background),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val r = 52.dp.toPx()
                    val w = 14.dp.toPx()
                    val c = Offset(30.dp.toPx(), size.height - 22.dp.toPx())
                    drawCircle(accent, r, c, style = Stroke(w))
                    val round = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    val path = Path()
                    if (info.success) {
                        path.moveTo(c.x - r * 0.45f, c.y + r * 0.02f)
                        path.lineTo(c.x - r * 0.12f, c.y + r * 0.36f)
                        path.lineTo(c.x + r * 0.5f, c.y - r * 0.3f)
                    } else {
                        path.moveTo(c.x - r * 0.34f, c.y - r * 0.34f)
                        path.lineTo(c.x + r * 0.34f, c.y + r * 0.34f)
                        path.moveTo(c.x + r * 0.34f, c.y - r * 0.34f)
                        path.lineTo(c.x - r * 0.34f, c.y + r * 0.34f)
                    }
                    drawPath(path, accent, style = round)
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .absolutePadding(left = 100.dp, right = 24.dp, top = 22.dp, bottom = 22.dp),
                ) {
                    Text(
                        text = info.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = ink,
                    )
                    if (info.line1 != null) {
                        Text(
                            text = info.line1,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ink,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                    if (info.line2 != null) {
                        Text(
                            text = info.line2,
                            style = MaterialTheme.typography.bodyLarge,
                            color = ink,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringRes(R.string.ui__backup__close)) }
        },
    )
}

/** A readable name for a chosen backup folder: "primary:Download/Backups" becomes "primary/Download/Backups". */
internal fun backupFolderLabel(uriString: String): String {
    if (uriString.isBlank()) return ""
    return runCatching {
        android.provider.DocumentsContract.getTreeDocumentId(android.net.Uri.parse(uriString)).replace(':', '/')
    }.getOrDefault(uriString)
}

/** A card row which can be clicked: a title and a smaller line under it. */
@Composable
internal fun ClickableCardItem(title: String, summary: String?, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
    ) {
        Text(text = title, style = MaterialTheme.typography.bodyLarge)
        if (summary != null) {
            Text(
                text = summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Asked after "Back up": with or without a password, with a warning about sensitive data. */
@Composable
internal fun PasswordChoiceDialog(onPassword: () -> Unit, onNone: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringRes(R.string.ui__backup__choice_title)) },
        text = { Text(stringRes(R.string.ui__backup__choice_warning)) },
        confirmButton = {
            TextButton(onClick = onPassword) { Text(stringRes(R.string.ui__backup__choice_with)) }
        },
        dismissButton = {
            TextButton(onClick = onNone) { Text(stringRes(R.string.ui__backup__choice_without)) }
        },
    )
}
