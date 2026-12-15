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

package dev.patrickgold.florisboard.app.settings.advanced

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.BuildConfig
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceModel
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.app.LocalNavController
import dev.patrickgold.florisboard.cacheManager
import dev.patrickgold.florisboard.clipboardManager
import dev.patrickgold.florisboard.ime.clipboard.provider.ClipboardFileStorage
import dev.patrickgold.florisboard.ime.clipboard.provider.ClipboardItem
import dev.patrickgold.florisboard.ime.clipboard.provider.ItemType
import dev.patrickgold.florisboard.lib.cache.CacheManager
import dev.patrickgold.florisboard.lib.compose.FlorisScreen
import dev.patrickgold.florisboard.lib.ext.ExtensionManager
import dev.patrickgold.florisboard.lib.io.ZipUtils
import dev.patrickgold.florisboard.ime.nlp.UiLearned
import dev.patrickgold.florisboard.ime.uikb.UiCustomThemes
import dev.patrickgold.florisboard.ime.uikb.UiThemeShare
import dev.patrickgold.florisboard.ime.uikb.UiVault
import kotlinx.coroutines.withContext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import java.io.File
import dev.patrickgold.jetpref.datastore.runtime.AndroidAppDataStorage
import dev.patrickgold.jetpref.datastore.runtime.FileBasedStorage
import dev.patrickgold.jetpref.datastore.runtime.ImportStrategy
import dev.patrickgold.jetpref.datastore.ui.Preference
import java.io.FileNotFoundException
import java.text.DateFormat
import java.util.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.florisboard.lib.android.readToFile
import org.florisboard.lib.android.stringRes as stringResOf
import org.florisboard.lib.compose.FlorisButtonBar
import org.florisboard.lib.compose.FlorisCardDefaults
import org.florisboard.lib.compose.FlorisOutlinedBox
import org.florisboard.lib.compose.FlorisOutlinedButton
import org.florisboard.lib.compose.defaultFlorisOutlinedBox
import org.florisboard.lib.compose.stringRes
import org.florisboard.lib.kotlin.io.deleteContentsRecursively
import org.florisboard.lib.kotlin.io.readJson
import org.florisboard.lib.kotlin.io.subDir
import org.florisboard.lib.kotlin.io.subFile

object Restore {
    const val MIN_VERSION_CODE = 64
    const val PACKAGE_NAME = "dev.patrickgold.florisboard"
    const val UI_PACKAGE_NAME = "com.k.uikeyboard"
    const val BACKUP_ARCHIVE_FILE_NAME = "backup.zip"
}

/** What a restore brought back, shown on the result card. */
private class RestoreSummary(
    var settings: Boolean = false,
    var themesAdded: Int = 0,
    var themesSkipped: Int = 0,
    var learned: Boolean = false,
    var clipboard: Int = 0,
    var wallet: UiVault.ImportResult? = null,
)

@Composable
fun RestoreScreen() = FlorisScreen {
    title = stringRes(R.string.backup_and_restore__restore__title)
    previewFieldVisible = false

    val navController = LocalNavController.current
    val context = LocalContext.current
    val cacheManager by context.cacheManager()

    val restoreFilesSelector = remember { Backup.FilesSelector() }
    var importStrategy by remember { mutableStateOf(ImportStrategy.Merge) }
    // TODO: rememberCoroutineScope() is unusable because it provides the scope in a cancelled state, which does
    //  not make sense at all. I suspect that this is a bug and once it is resolved we can use it here again.
    val restoreScope = remember { CoroutineScope(Dispatchers.Main) }
    var restoreWorkspace by remember {
        mutableStateOf<CacheManager.BackupAndRestoreWorkspace?>(null)
    }

    val walletGate = rememberWalletGate()
    // A selected encrypted file waits here for its password
    var pendingWorkspace by remember { mutableStateOf<CacheManager.BackupAndRestoreWorkspace?>(null) }
    var pendingFile by remember { mutableStateOf<File?>(null) }
    var pendingKind by remember { mutableStateOf(0) }
    var passwordWrong by remember { mutableStateOf(false) }
    var passwordBusy by remember { mutableStateOf(false) }
    var hasWallet by remember { mutableStateOf(false) }
    var hasThemes by remember { mutableStateOf(false) }
    var hasLearned by remember { mutableStateOf(false) }
    val prefs by FlorisPreferenceStore
    var resultCard by remember { mutableStateOf<ResultInfo?>(null) }

    fun failCard(reason: String?) {
        resultCard = ResultInfo(
            success = false,
            title = context.stringResOf(R.string.ui__result__restore_fail),
            line1 = context.stringResOf(R.string.ui__result__reason_label) + " " + (reason ?: ""),
        )
    }

    fun okCard(summary: RestoreSummary, close: Boolean) {
        val lines = ArrayList<String>()
        if (summary.settings) lines.add(context.stringResOf(R.string.ui__result__settings_restored))
        if (summary.themesAdded + summary.themesSkipped > 0) {
            lines.add(
                context.stringResOf(
                    R.string.ui__result__themes_restored,
                    "added" to summary.themesAdded,
                    "skipped" to summary.themesSkipped,
                )
            )
        }
        if (summary.learned) lines.add(context.stringResOf(R.string.ui__result__learned_restored))
        if (summary.clipboard > 0) {
            lines.add(context.stringResOf(R.string.ui__result__clipboard_restored, "count" to summary.clipboard))
        }
        summary.wallet?.let {
            lines.add(context.stringResOf(R.string.ui__result__wallet_added, "cards" to it.cards, "logins" to it.logins))
        }
        resultCard = ResultInfo(
            success = true,
            title = context.stringResOf(R.string.ui__result__restore_ok),
            line1 = lines.joinToString("\n").ifBlank { null },
            closeScreen = close,
        )
    }

    // Opens the unzipped backup: reads its metadata and decides about warnings and errors
    fun openWorkspace(workspace: CacheManager.BackupAndRestoreWorkspace) {
        ZipUtils.unzip(workspace.zipFile, workspace.outputDir)
        workspace.metadata = try {
            workspace.outputDir.subFile(Backup.METADATA_JSON_NAME).readJson()
        } catch (e: FileNotFoundException) {
            error("Invalid archive: either backup_metadata.json is missing or file is not a ZIP archive.")
        }
        workspace.restoreWarningId = when {
            workspace.metadata.versionCode != BuildConfig.VERSION_CODE -> {
                R.string.backup_and_restore__restore__metadata_warn_different_version
            }
            !(workspace.metadata.packageName.startsWith(Restore.PACKAGE_NAME) ||
                workspace.metadata.packageName.startsWith(Restore.UI_PACKAGE_NAME)) -> {
                R.string.backup_and_restore__restore__metadata_warn_different_vendor
            }
            else -> null
        }
        workspace.restoreErrorId = when {
            workspace.metadata.packageName.isBlank() || workspace.metadata.versionCode < Restore.MIN_VERSION_CODE -> {
                R.string.backup_and_restore__restore__metadata_error_invalid_metadata
            }
            else -> null
        }
        hasWallet = workspace.outputDir.subDir("wallet").subFile(Backup.WALLET_JSON_NAME).exists()
        hasThemes = workspace.outputDir.subDir(Backup.THEMES_DIR_NAME).listFiles()
            ?.any { it.name.endsWith(Backup.THEME_FILE_EXT) } == true
        hasLearned = workspace.outputDir.subDir(Backup.LEARNED_DIR_NAME).subFile(Backup.LEARNED_FILE_NAME).isFile
        restoreWorkspace = workspace
    }

    val restoreDataFromFileSystemLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri ->
            if (uri == null) return@rememberLauncherForActivityResult
            runCatching {
                restoreWorkspace?.close()
                restoreWorkspace = null
                pendingWorkspace?.close()
                pendingWorkspace = null
                pendingFile = null
                val workspace = cacheManager.backupAndRestore.new()
                val selected = workspace.inputDir.subFile("selected.bin")
                context.contentResolver.readToFile(uri, selected)
                val kind = UiVault.backupFileKind(selected)
                if (kind == 0) {
                    // A normal (not encrypted) zip, for example from an older version
                    workspace.zipFile = workspace.inputDir.subFile(Restore.BACKUP_ARCHIVE_FILE_NAME)
                    selected.copyTo(workspace.zipFile, overwrite = true)
                    selected.delete()
                    openWorkspace(workspace)
                } else {
                    passwordWrong = false
                    pendingKind = kind
                    pendingFile = selected
                    pendingWorkspace = workspace
                }
            }.onFailure { error -> failCard(error.localizedMessage) }
        },
    )

    suspend fun performRestore(): RestoreSummary {
        val workspace = restoreWorkspace!!
        val summary = RestoreSummary()
        val shouldReset = importStrategy == ImportStrategy.Erase
        if (restoreFilesSelector.jetprefDatastore) {
            val file = workspace.outputDir
                .subDir(AndroidAppDataStorage.JETPREF_DIR_NAME)
                .subFile("${FlorisPreferenceModel.NAME}.${AndroidAppDataStorage.JETPREF_FILE_EXT}")
            if (file.exists()) {
                val fileBasedStorage = FileBasedStorage(file.path)
                FlorisPreferenceStore.import(importStrategy, fileBasedStorage).getOrThrow()
                summary.settings = true
            }
        }
        if (restoreFilesSelector.customThemes && hasThemes) {
            withContext(Dispatchers.IO) {
                UiCustomThemes.ensureLoaded(context)
                if (shouldReset) UiCustomThemes.deleteAll(context)
                workspace.outputDir.subDir(Backup.THEMES_DIR_NAME).listFiles()
                    ?.filter { it.name.endsWith(Backup.THEME_FILE_EXT) }
                    ?.sortedBy { it.name }
                    ?.forEach {
                        val imported = UiThemeShare.import(context, android.net.Uri.fromFile(it))
                        if (imported != null) {
                            if (imported.alreadyHad) summary.themesSkipped++ else summary.themesAdded++
                        }
                    }
            }
            // The restored settings may name a custom theme which now has another id: do not keep a dangling one
            val activeId = prefs.theme.uiCustomThemeId.get()
            if (activeId.isNotBlank() && UiCustomThemes.find(activeId) == null) prefs.theme.uiCustomThemeId.set("")
        }
        if (restoreFilesSelector.learnedWords && hasLearned) {
            summary.learned = withContext(Dispatchers.IO) {
                UiLearned.mergeFrom(
                    context,
                    workspace.outputDir.subDir(Backup.LEARNED_DIR_NAME).subFile(Backup.LEARNED_FILE_NAME),
                    replace = shouldReset,
                )
            }
        }
        val clipboardManager = context.clipboardManager().value
        if (shouldReset) {
            clipboardManager.clearFullHistory()
            ClipboardFileStorage.resetClipboardFileStorage(context)
        }

        if (restoreFilesSelector.provideClipboardItems()) {
            val clipboardFilesDir = workspace.outputDir.subDir("clipboard")

            if (restoreFilesSelector.clipboardTextItems) {
                val clipboardItems = clipboardFilesDir.subFile(Backup.CLIPBOARD_TEXT_ITEMS_JSON_NAME)
                if (clipboardItems.exists()) {
                    val clipboardItemsList = clipboardItems.readJson<List<ClipboardItem>>()
                    val textItems = clipboardItemsList.filter { it.type == ItemType.TEXT }
                    clipboardManager.restoreHistory(items = textItems)
                    summary.clipboard += textItems.size
                }
            }
            if (restoreFilesSelector.clipboardImageItems) {
                val clipboardItems = clipboardFilesDir.subFile(Backup.CLIPBOARD_IMAGES_JSON_NAME)
                if (clipboardItems.exists()) {
                    val clipboardItemsList = clipboardItems.readJson<List<ClipboardItem>>()
                    for (item in clipboardItemsList.filter { it.type == ItemType.IMAGE }) {
                        ClipboardFileStorage.insertFileFromBackupIfNotExisting(
                            context,
                            clipboardFilesDir.subFile(
                                relPath = "${ClipboardFileStorage.CLIPBOARD_FILES_PATH}/${
                                    item.uri!!.path!!.split(
                                        '/'
                                    ).last()
                                }"
                            )
                        )
                    }
                    val imageItems = clipboardItemsList.filter { it.type == ItemType.IMAGE }
                    clipboardManager.restoreHistory(items = imageItems)
                    summary.clipboard += imageItems.size
                }
            }
            if (restoreFilesSelector.clipboardVideoItems) {
                val clipboardItems = clipboardFilesDir.subFile(Backup.CLIPBOARD_VIDEO_JSON_NAME)
                if (clipboardItems.exists()) {
                    val clipboardItemsList = clipboardItems.readJson<List<ClipboardItem>>()
                    for (item in clipboardItemsList.filter { it.type == ItemType.VIDEO }) {
                        ClipboardFileStorage.insertFileFromBackupIfNotExisting(
                            context,
                            clipboardFilesDir.subFile(
                                relPath = "${ClipboardFileStorage.CLIPBOARD_FILES_PATH}/${
                                    item.uri!!.path!!.split(
                                        '/'
                                    ).last()
                                }"
                            )
                        )
                    }
                    val videoItems = clipboardItemsList.filter { it.type == ItemType.VIDEO }
                    clipboardManager.restoreHistory(items = videoItems)
                    summary.clipboard += videoItems.size
                }
            }
        }
        if (restoreFilesSelector.wallet && hasWallet) {
            try {
                val walletFile = workspace.outputDir.subDir("wallet").subFile(Backup.WALLET_JSON_NAME)
                val backup = UiVault.parseBackupJson(walletFile.readText())
                if (backup != null) {
                    summary.wallet = withContext(kotlinx.coroutines.Dispatchers.IO) { UiVault.mergeBackup(context, backup) }
                }
            } finally {
                UiVault.lockSettings()
            }
        }
        return summary
    }

    bottomBar {
        FlorisButtonBar {
            ButtonBarSpacer()
            ButtonBarTextButton(
                onClick = {
                    restoreWorkspace?.close()
                    navController.navigateUp()
                },
                text = stringRes(R.string.action__cancel),
            )
            ButtonBarButton(
                onClick = {
                    val startRestore = {
                        restoreScope.launch(Dispatchers.Main) {
                            try {
                                okCard(performRestore(), close = true)
                            } catch (e: Throwable) {
                                e.printStackTrace()
                                failCard(e.localizedMessage)
                            }
                        }
                        Unit
                    }
                    if (restoreFilesSelector.wallet && hasWallet) walletGate { startRestore() } else startRestore()
                },
                text = stringRes(R.string.action__restore),
                enabled = restoreWorkspace != null && restoreWorkspace?.restoreErrorId == null,
            )
        }
    }

    content {
        OptionCardGroup(
            title = stringRes(R.string.backup_and_restore__restore__mode),
            items = listOf(
                {
                    RadioListItem(
                        onClick = { importStrategy = ImportStrategy.Merge },
                        selected = importStrategy == ImportStrategy.Merge,
                        text = stringRes(R.string.backup_and_restore__restore__mode_merge),
                    )
                },
                {
                    RadioListItem(
                        onClick = { importStrategy = ImportStrategy.Erase },
                        selected = importStrategy == ImportStrategy.Erase,
                        text = stringRes(R.string.backup_and_restore__restore__mode_erase_and_overwrite),
                    )
                },
            ),
        )
        OptionCardGroup(
            title = stringRes(R.string.ui__backup__file_title),
            items = listOf(
                {
                    androidx.compose.foundation.layout.Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                runCatching {
                                    restoreDataFromFileSystemLauncher.launch("*/*")
                                }.onFailure { error -> failCard(error.localizedMessage) }
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                    ) {
                        Text(text = stringRes(R.string.action__select_file), style = MaterialTheme.typography.bodyLarge)
                    }
                },
            ),
        )
        val workspace = restoreWorkspace
        if (workspace == null) {
            Text(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 16.dp),
                text = stringRes(R.string.state__no_file_selected),
                fontStyle = FontStyle.Italic,
            )
        } else {
            FlorisOutlinedBox(
                modifier = Modifier.defaultFlorisOutlinedBox(),
                title = stringRes(R.string.backup_and_restore__restore__metadata),
            ) {
                Preference(
                    icon = Icons.Default.Code,
                    title = workspace.metadata.packageName,
                )
                Preference(
                    icon = Icons.Outlined.Info,
                    title = "${workspace.metadata.versionName} (${workspace.metadata.versionCode})",
                )
                Preference(
                    icon = Icons.Default.Schedule,
                    title = remember(workspace.metadata.timestamp) {
                        val formatter = DateFormat.getDateTimeInstance()
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = workspace.metadata.timestamp
                        formatter.format(calendar.time)
                    },
                )
                if (workspace.restoreErrorId != null) {
                    Column(modifier = Modifier.padding(FlorisCardDefaults.ContentPadding)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .padding(bottom = 8.dp)
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.56f))
                        )
                        Text(
                            text = stringRes(workspace.restoreErrorId!!),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            fontStyle = FontStyle.Italic,
                        )
                    }
                } else if (workspace.restoreWarningId != null) {
                    Column(modifier = Modifier.padding(FlorisCardDefaults.ContentPadding)) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(9.dp)
                                .padding(bottom = 8.dp)
                                .background(LocalContentColor.current)
                        )
                        Text(
                            text = stringRes(workspace.restoreWarningId!!),
                            style = MaterialTheme.typography.bodyMedium,
                            color = LocalContentColor.current,
                            fontStyle = FontStyle.Italic,
                        )
                    }
                }
            }
            if (workspace.restoreErrorId == null) {
                BackupFilesSelector(
                    filesSelector = restoreFilesSelector,
                    title = stringRes(R.string.backup_and_restore__restore__files),
                    showWallet = hasWallet,
                    showCustomThemes = hasThemes,
                    showLearnedWords = hasLearned,
                    walletText = stringRes(R.string.ui__backup__wallet_restore),
                )
            }
        }
        val waiting = pendingWorkspace
        if (waiting != null) {
            BackupPasswordDialog(
                confirm = false,
                wrong = passwordWrong,
                busy = passwordBusy,
                onDismiss = {
                    waiting.close()
                    pendingWorkspace = null
                    pendingFile = null
                },
                onOk = { password ->
                    val selected = pendingFile
                    if (selected != null) {
                        passwordWrong = false
                        passwordBusy = true
                        restoreScope.launch(Dispatchers.Main) {
                            try {
                                if (pendingKind == 2) {
                                    waiting.zipFile = waiting.inputDir.subFile(Restore.BACKUP_ARCHIVE_FILE_NAME)
                                    val ok = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        UiVault.decryptBackupFile(selected, waiting.zipFile, password.toCharArray())
                                    }
                                    if (!ok) {
                                        passwordWrong = true
                                    } else {
                                        pendingFile = null
                                        pendingWorkspace = null
                                        runCatching { openWorkspace(waiting) }.onFailure { error ->
                                            failCard(error.localizedMessage)
                                        }
                                    }
                                } else {
                                    // Old wallet-only backup file (UIKB1)
                                    val backup = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                        UiVault.decryptLegacy(selected.readBytes(), password.toCharArray())
                                    }
                                    if (backup == null) {
                                        passwordWrong = true
                                    } else {
                                        pendingFile = null
                                        pendingWorkspace = null
                                        waiting.close()
                                        walletGate {
                                            restoreScope.launch(Dispatchers.Main) {
                                                val result = withContext(kotlinx.coroutines.Dispatchers.IO) {
                                                    runCatching { UiVault.mergeBackup(context, backup) }.getOrNull()
                                                }
                                                UiVault.lockSettings()
                                                if (result != null) okCard(RestoreSummary(wallet = result), close = false)
                                                else failCard(null)
                                            }
                                        }
                                    }
                                }
                            } finally {
                                passwordBusy = false
                            }
                        }
                    }
                },
            )
        }
        resultCard?.let { info ->
            ResultCardDialog(info = info, onDismiss = {
                resultCard = null
                if (info.closeScreen) navController.navigateUp()
            })
        }
    }
}
