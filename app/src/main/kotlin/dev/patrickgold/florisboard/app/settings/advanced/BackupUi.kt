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
import androidx.compose.foundation.background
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
