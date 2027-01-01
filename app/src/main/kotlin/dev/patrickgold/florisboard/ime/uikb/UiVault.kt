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

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.SystemClock
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@Serializable
data class VaultCard(
    val id: String,
    val title: String = "",
    val holder: String = "",
    val number: String = "",
    val expiry: String = "",
    val hasImage: Boolean = false,
)

@Serializable
data class VaultLogin(
    val id: String,
    val site: String = "",
    val username: String = "",
    val password: String = "",
    val hasImage: Boolean = false,
)

/** The content of a backup file: the wallet data plus the pictures (base64 JPEG by entry id). */
@Serializable
data class VaultBackup(
    val cards: List<VaultCard> = emptyList(),
    val logins: List<VaultLogin> = emptyList(),
    val images: Map<String, String> = emptyMap(),
)

@Serializable
data class VaultData(
    val cards: List<VaultCard> = emptyList(),
    val logins: List<VaultLogin> = emptyList(),
)

/**
 * The saved payment cards and website logins. Everything is stored on the phone only, encrypted (AES-GCM) with a key
 * that lives in the Android Keystore. The key is NOT bound to the fingerprint / screen lock, so the data survives
 * changes of the lock; the fingerprint / pattern is asked by the app before anything is shown (see
 * [UiVaultAuthActivity]). The data is kept in memory only while the keyboard panel or the settings screen is open.
 */
object UiVault {
    private const val KEY_ALIAS = "ui_vault_key"
    private const val FILE_NAME = "ui_vault.bin"
    private const val IMAGE_DIR = "ui_vault_images"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    /** The decrypted data, only filled while [imeUnlocked] or [settingsUnlocked]. */
    var data by mutableStateOf(VaultData())
        private set

    var imeUnlocked by mutableStateOf(false)
        private set
    var settingsUnlocked by mutableStateOf(false)
        private set

    /** True if the saved file exists but could not be decrypted (for example the key was lost). */
    var unreadable by mutableStateOf(false)
        private set

    /** Increases when an image changed, so the pictures are loaded again. */
    var imageVersion by mutableIntStateOf(0)
        private set

    /** The keyboard asked for the panel and the keyboard window is away for the fingerprint screen. */
    var pendingPanel = false

    /** True while the picture gallery is open from the settings (the settings screen must not lock meanwhile). */
    var pickerOpen = false

    /** Time (uptime) of the last value typed into a field from the cards panel: it must not be learned as a word. */
    var lastInsertAt = 0L
    private var imeUnlockedAt = 0L
    private val uiHandler = android.os.Handler(android.os.Looper.getMainLooper())

    /**
     * Called when the keyboard starts for a field. Opens the panel only if the fingerprint check was just done;
     * an old, forgotten unlock is closed instead (the panel must never open without a fresh check).
     */
    fun openPendingPanelIfFresh() {
        if (!imeUnlocked || !pendingPanel) return
        if (SystemClock.uptimeMillis() - imeUnlockedAt <= 15000) {
            UiPanelState.panel = UiPanel.VAULT
        } else {
            lockIme()
        }
    }

    // ---- Opening and closing ----

    /** Called from the keyboard: opens the panel, after the fingerprint / pattern was accepted. */
    fun requestFromKeyboard(context: Context) {
        if (imeUnlocked) {
            UiPanelState.panel = UiPanel.VAULT
            return
        }
        pendingPanel = true
        if (checkedRecently()) {
            unlock(context, "ime")
        } else {
            launchAuth(context, "ime")
        }
    }

    /** The time of the last real fingerprint / lock check. */
    private var lastAuthAt = 0L

    /** The chosen "unlock duration" in seconds (default 20). */
    fun lockSeconds(): Int = runCatching {
        val prefs by dev.patrickgold.florisboard.app.FlorisPreferenceStore
        prefs.smartbar.uiVaultLockSeconds.get()
    }.getOrDefault(20)

    /** Milliseconds left until the next real fingerprint / lock check is needed (0 = needed now). */
    fun lockRemainingMs(): Long {
        if (lastAuthAt == 0L) return 0L
        return (lockSeconds() * 1000L - (SystemClock.uptimeMillis() - lastAuthAt)).coerceAtLeast(0L)
    }

    /** True if the last real check was less than the chosen "unlock duration" (default 20 s) ago. */
    fun checkedRecently(): Boolean {
        if (lastAuthAt == 0L) return false
        return SystemClock.uptimeMillis() - lastAuthAt <= lockSeconds() * 1000L
    }

    /** Called by the auth screen after a real check. */
    fun markChecked() {
        lastAuthAt = SystemClock.uptimeMillis()
    }

    fun launchAuth(context: Context, target: String) {
        val intent = Intent(context, UiVaultAuthActivity::class.java)
            .putExtra(UiVaultAuthActivity.EXTRA_TARGET, target)
            // Always a task of its own (never the app's task), so the app is not brought to the front
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        runCatching { context.startActivity(intent) }
    }

    /** Called by the auth screen after a successful check. */
    fun unlock(context: Context, target: String) {
        if (target == "save") {
            // Saving a login offered by the keyboard: the data is open only while it is compared and written
            val wasOpen = imeUnlocked || settingsUnlocked
            if (!wasOpen) load(context.applicationContext)
            try {
                UiLoginSave.onUnlocked(context.applicationContext)
            } finally {
                if (!wasOpen) clearIfClosed()
            }
            return
        }
        if (!imeUnlocked && !settingsUnlocked) load(context.applicationContext)
        if (target == "ime") {
            imeUnlocked = true
            imeUnlockedAt = SystemClock.uptimeMillis()
            // If the panel is not shown within a short time, lock again (the data must not stay open in memory)
            uiHandler.postDelayed({
                if (imeUnlocked && UiPanelState.panel != UiPanel.VAULT) lockIme()
            }, 20000)
            if (pendingPanel) {
                UiPanelState.panel = UiPanel.VAULT
                // The keyboard was hidden by the fingerprint screen: bring it back without waiting for a tap
                for (delay in longArrayOf(250, 900)) {
                    uiHandler.postDelayed({
                        if (imeUnlocked && pendingPanel) {
                            runCatching {
                                dev.patrickgold.florisboard.FlorisImeService.showKeyboard()
                            }
                        }
                    }, delay)
                }
            }
        } else {
            settingsUnlocked = true
        }
    }

    fun lockIme() {
        imeUnlocked = false
        pendingPanel = false
        clearIfClosed()
    }

    fun lockSettings() {
        settingsUnlocked = false
        clearIfClosed()
    }

    /** The keyboard window was hidden. The short delay keeps the fingerprint screen itself from locking again. */
    fun onKeyboardHidden() {
        if (imeUnlocked && SystemClock.uptimeMillis() - imeUnlockedAt > 2000) lockIme()
    }

    private fun clearIfClosed() {
        if (!imeUnlocked && !settingsUnlocked) {
            data = VaultData()
            unreadable = false
        }
    }

    // ---- Encryption ----

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private fun file(context: Context) = File(context.filesDir, FILE_NAME)

    private fun load(context: Context) {
        val f = file(context)
        if (!f.exists()) {
            data = VaultData()
            unreadable = false
            return
        }
        try {
            val bytes = f.readBytes()
            val iv = bytes.copyOfRange(0, 12)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            val plain = cipher.doFinal(bytes, 12, bytes.size - 12)
            data = json.decodeFromString(VaultData.serializer(), String(plain, Charsets.UTF_8))
            unreadable = false
        } catch (e: Exception) {
            data = VaultData()
            unreadable = true
        }
    }

    /**
     * Reads the saved logins WITHOUT opening the wallet (no fingerprint, nothing is kept or shown): used only by the
     * keyboard to find out whether a typed login is already saved. The key is not tied to the fingerprint.
     * Returns null if there is no file or it cannot be read.
     */
    fun peekLogins(context: Context): List<VaultLogin>? {
        val f = file(context.applicationContext)
        if (!f.exists()) return emptyList()
        return try {
            val bytes = f.readBytes()
            val iv = bytes.copyOfRange(0, 12)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, iv))
            val plain = cipher.doFinal(bytes, 12, bytes.size - 12)
            json.decodeFromString(VaultData.serializer(), String(plain, Charsets.UTF_8)).logins
        } catch (e: Exception) {
            null
        }
    }

    private fun save(context: Context, newData: VaultData) {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(json.encodeToString(VaultData.serializer(), newData).toByteArray(Charsets.UTF_8))
        val target = file(context)
        // If the old file could not be read, keep a copy of it before it is replaced (it may be readable later)
        if (unreadable && target.exists()) {
            runCatching { target.copyTo(File(context.filesDir, "$FILE_NAME.bak"), overwrite = true) }
        }
        val tmp = File(context.filesDir, "$FILE_NAME.tmp")
        tmp.writeBytes(cipher.iv + encrypted)
        if (!tmp.renameTo(target)) {
            tmp.delete()
            throw java.io.IOException("Could not save the vault file")
        }
        data = newData
        unreadable = false
    }

    // ---- Changes (only while unlocked) ----

    fun newId(): String = java.util.UUID.randomUUID().toString().replace("-", "").take(16)

    fun upsertCard(context: Context, card: VaultCard) {
        val list = data.cards
        val updated = if (list.any { it.id == card.id }) list.map { if (it.id == card.id) card else it } else list + card
        save(context.applicationContext, data.copy(cards = updated))
    }

    fun upsertLogin(context: Context, login: VaultLogin) {
        val list = data.logins
        val updated = if (list.any { it.id == login.id }) list.map { if (it.id == login.id) login else it } else list + login
        save(context.applicationContext, data.copy(logins = updated))
    }

    /** Saves the cards in the order of [ids] (entries that are not listed keep their order at the end). */
    fun reorderCards(context: Context, ids: List<String>) {
        val byId = data.cards.associateBy { it.id }
        val sorted = ids.mapNotNull { byId[it] } + data.cards.filter { it.id !in ids }
        save(context.applicationContext, data.copy(cards = sorted))
    }

    /** Saves the logins in the order of [ids] (entries that are not listed keep their order at the end). */
    fun reorderLogins(context: Context, ids: List<String>) {
        val byId = data.logins.associateBy { it.id }
        val sorted = ids.mapNotNull { byId[it] } + data.logins.filter { it.id !in ids }
        save(context.applicationContext, data.copy(logins = sorted))
    }

    fun deleteCard(context: Context, id: String) {
        deleteImageFile(context, id)
        save(context.applicationContext, data.copy(cards = data.cards.filter { it.id != id }))
    }

    fun deleteLogin(context: Context, id: String) {
        deleteImageFile(context, id)
        save(context.applicationContext, data.copy(logins = data.logins.filter { it.id != id }))
    }

    // ---- Pictures ----

    private fun imageFile(context: Context, id: String) = File(File(context.filesDir, IMAGE_DIR), "$id.jpg")

    private fun deleteImageFile(context: Context, id: String) {
        runCatching { imageFile(context, id).delete() }
        imageVersion++
    }

    /** Copies the picked picture into the app folder, scaled down. Returns true on success. */
    fun saveImage(context: Context, id: String, uri: Uri): Boolean {
        return try {
            val resolver = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= 900 || bounds.outHeight / (sample * 2) >= 900) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return false
            val f = imageFile(context, id)
            f.parentFile?.mkdirs()
            f.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 82, it) }
            imageVersion++
            true
        } catch (e: Exception) {
            false
        }
    }

    /** Saves an already cropped picture (from the picture editor) for an entry. Returns true on success. */
    fun saveBitmap(context: Context, id: String, bitmap: Bitmap): Boolean {
        return try {
            val f = imageFile(context, id)
            f.parentFile?.mkdirs()
            f.outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 82, it) }
            imageVersion++
            true
        } catch (e: Exception) {
            false
        }
    }

    fun loadImage(context: Context, id: String): Bitmap? {
        return runCatching {
            val f = imageFile(context, id)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    }

    fun removeImageFile(context: Context, id: String) = deleteImageFile(context, id)

    // ---- Backup (export / import with a password) ----

    private val BACKUP_MAGIC = "UIKB1".toByteArray(Charsets.US_ASCII)
    private const val BACKUP_ITERATIONS = 210_000

    private fun backupKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, BACKUP_ITERATIONS, 256)
        val bytes = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
        spec.clearPassword()
        return SecretKeySpec(bytes, "AES")
    }

    /** Copies the open wallet (cards, logins, pictures as base64) for a backup. Only call while the wallet is open. */
    fun snapshotBackup(context: Context): VaultBackup {
        val app = context.applicationContext
        val images = HashMap<String, String>()
        val ids = data.cards.filter { it.hasImage }.map { it.id } + data.logins.filter { it.hasImage }.map { it.id }
        for (id in ids) {
            val f = imageFile(app, id)
            if (f.exists()) images[id] = android.util.Base64.encodeToString(f.readBytes(), android.util.Base64.NO_WRAP)
        }
        return VaultBackup(data.cards, data.logins, images)
    }

    fun backupJson(backup: VaultBackup): String = json.encodeToString(VaultBackup.serializer(), backup)

    fun parseBackupJson(text: String): VaultBackup? =
        runCatching { json.decodeFromString(VaultBackup.serializer(), text) }.getOrNull()

    // ---- Whole-app backup file ("UIKB2"): the zip of the backup screen, encrypted with the user's password ----

    private val BACKUP2_MAGIC = "UIKB2".toByteArray(Charsets.US_ASCII)

    /** 0 = plain file (a normal zip), 1 = old wallet-only backup ("UIKB1"), 2 = encrypted whole backup ("UIKB2"). */
    fun backupFileKind(file: File): Int {
        val head = ByteArray(5)
        val n = runCatching { file.inputStream().use { it.read(head) } }.getOrDefault(0)
        if (n != 5) return 0
        return when {
            head.contentEquals(BACKUP2_MAGIC) -> 2
            head.contentEquals(BACKUP_MAGIC) -> 1
            else -> 0
        }
    }

    /** Writes "UIKB2" + salt (16) + iv (12) + AES-GCM([src]) to [dst]. Slow: call it off the main thread. */
    fun encryptBackupFile(src: File, dst: File, password: CharArray) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, backupKey(password, salt))
        dst.outputStream().use { out ->
            out.write(BACKUP2_MAGIC)
            out.write(salt)
            out.write(cipher.iv)
            javax.crypto.CipherOutputStream(out, cipher).use { cos ->
                src.inputStream().use { it.copyTo(cos) }
            }
        }
    }

    /**
     * Decrypts a "UIKB2" file into [dst] (a zip). Returns false if the password is wrong or the file is not a backup.
     * Slow: call it off the main thread.
     */
    fun decryptBackupFile(src: File, dst: File, password: CharArray): Boolean {
        return try {
            src.inputStream().use { inp ->
                val din = java.io.DataInputStream(inp)
                val magic = ByteArray(BACKUP2_MAGIC.size)
                din.readFully(magic)
                if (!magic.contentEquals(BACKUP2_MAGIC)) return false
                val salt = ByteArray(16)
                din.readFully(salt)
                val iv = ByteArray(12)
                din.readFully(iv)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, backupKey(password, salt), GCMParameterSpec(128, iv))
                javax.crypto.CipherInputStream(inp, cipher).use { cis ->
                    dst.outputStream().use { cis.copyTo(it) }
                }
            }
            // A wrong password gives no output or garbage: only a real zip counts as success
            java.util.zip.ZipFile(dst).close()
            true
        } catch (e: Exception) {
            runCatching { dst.delete() }
            false
        }
    }

    /**
     * Builds the encrypted backup file content: "UIKB1" + salt (16) + iv (12) + AES-GCM(JSON of [VaultBackup]).
     * The key comes from the password (PBKDF2), so the file can be opened on any phone with the same password.
     * Only call while the wallet is open ([settingsUnlocked]); slow, call it off the main thread.
     */
    fun createBackup(context: Context, password: CharArray): ByteArray {
        val plain = backupJson(snapshotBackup(context)).toByteArray(Charsets.UTF_8)
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, backupKey(password, salt))
        val encrypted = cipher.doFinal(plain)
        return BACKUP_MAGIC + salt + cipher.iv + encrypted
    }

    /** Result of an import: how many entries were added. */
    data class ImportResult(val cards: Int, val logins: Int)

    private fun writeImageBase64(context: Context, id: String, base64: String): Boolean {
        return runCatching {
            val f = imageFile(context, id)
            f.parentFile?.mkdirs()
            f.writeBytes(android.util.Base64.decode(base64, android.util.Base64.NO_WRAP))
            true
        }.getOrDefault(false)
    }

    /**
     * Opens a backup file and ADDS its entries to the wallet (nothing is removed or replaced). An entry is skipped if the
     * wallet already has the same card (number + expiry) or the same login (site + user name + password). Returns null if
     * the password is wrong or the file is not a backup. Only call while the wallet is open; slow, call it off the main thread.
     */
    fun importBackup(context: Context, bytes: ByteArray, password: CharArray): ImportResult? {
        val backup = decryptLegacy(bytes, password) ?: return null
        return mergeBackup(context, backup)
    }

    /** Opens an old wallet-only backup file ("UIKB1"). Returns null if the password is wrong or it is not a backup. */
    fun decryptLegacy(bytes: ByteArray, password: CharArray): VaultBackup? {
        return try {
            if (bytes.size < BACKUP_MAGIC.size + 16 + 12 + 16) return null
            if (!bytes.copyOfRange(0, BACKUP_MAGIC.size).contentEquals(BACKUP_MAGIC)) return null
            var pos = BACKUP_MAGIC.size
            val salt = bytes.copyOfRange(pos, pos + 16)
            pos += 16
            val iv = bytes.copyOfRange(pos, pos + 12)
            pos += 12
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, backupKey(password, salt), GCMParameterSpec(128, iv))
            val plain = cipher.doFinal(bytes, pos, bytes.size - pos)
            json.decodeFromString(VaultBackup.serializer(), String(plain, Charsets.UTF_8))
        } catch (e: Exception) {
            null
        }
    }

    /** ADDS the entries of [backup] to the open wallet (duplicates are skipped). Only call while the wallet is open. */
    fun mergeBackup(context: Context, backup: VaultBackup): ImportResult {
        val app = context.applicationContext
        val usedIds = (data.cards.map { it.id } + data.logins.map { it.id }).toMutableSet()
        fun digits(v: String) = v.filter { it.isDigit() }
        fun site(v: String) = v.trim().lowercase()

        val cards = ArrayList<VaultCard>(data.cards)
        var addedCards = 0
        for (c in backup.cards) {
            val dup = cards.any {
                if (digits(c.number).isNotEmpty()) digits(it.number) == digits(c.number) && it.expiry.trim() == c.expiry.trim()
                else it.id == c.id
            }
            if (dup) continue
            val id = if (c.id in usedIds) newId() else c.id
            usedIds += id
            val image = if (c.hasImage) backup.images[c.id] else null
            val hasImage = image != null && writeImageBase64(app, id, image)
            cards += c.copy(id = id, hasImage = hasImage)
            addedCards++
        }

        val logins = ArrayList<VaultLogin>(data.logins)
        var addedLogins = 0
        for (l in backup.logins) {
            val dup = logins.any { site(it.site) == site(l.site) && it.username == l.username && it.password == l.password }
            if (dup) continue
            val id = if (l.id in usedIds) newId() else l.id
            usedIds += id
            val image = if (l.hasImage) backup.images[l.id] else null
            val hasImage = image != null && writeImageBase64(app, id, image)
            logins += l.copy(id = id, hasImage = hasImage)
            addedLogins++
        }

        if (addedCards > 0 || addedLogins > 0) {
            save(app, data.copy(cards = cards, logins = logins))
            imageVersion++
        }
        return ImportResult(addedCards, addedLogins)
    }

    // ---- Display helpers ----

    fun maskedNumber(number: String): String {
        val digits = number.filter { it.isLetterOrDigit() }
        return if (digits.length <= 4) digits else "•••• " + digits.takeLast(4)
    }
}
