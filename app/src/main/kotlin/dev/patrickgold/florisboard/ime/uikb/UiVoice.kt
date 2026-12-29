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

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import dev.patrickgold.florisboard.FlorisImeService
import dev.patrickgold.florisboard.R
import dev.patrickgold.florisboard.app.FlorisPreferenceStore
import dev.patrickgold.florisboard.ime.keyboard.FlorisImeSizing
import dev.patrickgold.florisboard.ime.theme.FlorisImeUi
import org.florisboard.lib.snygg.ui.SnyggText

private val VoiceGreen = Color(0xFF43D17A)
private val VoiceGrey = Color(0xFF4A4D50)
private val VoiceAmber = Color(0xFFE0A030)

/**
 * The built-in voice typing: uses Android's speech recognizer and writes the spoken text into the field. It is
 * shown in the place of the toolbar (see [UiVoiceBar]). The state is kept here, outside of the UI.
 */
object UiVoice {
    enum class Mode { OFF, LISTENING, PAUSED }

    /** What the recognizer is really doing while [mode] is LISTENING. */
    enum class Phase { PREPARING, READY, HEARING }

    /** PREPARING: between two phrases (speech is lost now); READY: the recognizer waits for speech; HEARING: speech detected. */
    var phase by mutableStateOf(Phase.PREPARING)
        private set

    var mode by mutableStateOf(Mode.OFF)
        private set

    /** A string resource id shown instead of the normal status text (a problem, or "microphone permission"). */
    var messageRes by mutableStateOf<Int?>(null)
        private set

    private val prefs by FlorisPreferenceStore

    private val handler = Handler(Looper.getMainLooper())
    private var recognizer: SpeechRecognizer? = null
    private var appContext: Context? = null
    private var language: String = "ar-SA"

    /** Number of characters of the not yet final phrase that we have written to the field. */
    private var partialLength = 0
    private var lastPartialText = ""
    private var mutedStreams: List<Int> = emptyList()

    /** True from startListening until the recognizer reports a result or an error. */
    private var busy = false
    private var lastEvent = 0L
    private var failures = 0

    /** The finished phrases written by voice (newest last), for the "delete the last phrase" command. */
    private val written = ArrayList<String>()

    /** "Recognize without internet" was on when this listening session started. */
    private var useOffline = false

    /** Text of a finished phrase that could not be written (no input connection at that moment). */
    private var pending: String? = null
    /** The short "speak now" tone is played only for the first ready state after the user started / continued. */
    private var playReadyTone = false

    // Safety net: while the user wants listening, it must never stay silently stopped.
    private val watchdog = object : Runnable {
        override fun run() {
            if (mode != Mode.LISTENING) return
            val idle = android.os.SystemClock.uptimeMillis() - lastEvent
            if (!busy) {
                startListening()
            } else if (idle > 20000) {
                resetRecognizer()
                startListening()
            }
            handler.postDelayed(this, 1500)
        }
    }

    private fun resetRecognizer() {
        busy = false
        recognizer?.let {
            runCatching { it.cancel() }
            runCatching { it.destroy() }
        }
        recognizer = null
    }

    private fun startWatchdog() {
        handler.removeCallbacks(watchdog)
        lastEvent = android.os.SystemClock.uptimeMillis()
        handler.postDelayed(watchdog, 1500)
    }

    // The recognizer plays a start/stop sound every time it restarts; the sound streams are muted while listening.
    private fun muteSounds() {
        val ctx = appContext ?: return
        if (mutedStreams.isNotEmpty()) return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        mutedStreams = listOf(AudioManager.STREAM_NOTIFICATION, AudioManager.STREAM_SYSTEM, AudioManager.STREAM_MUSIC)
            .filter { stream ->
                runCatching {
                    if (am.isStreamMute(stream)) {
                        false
                    } else {
                        am.adjustStreamVolume(stream, AudioManager.ADJUST_MUTE, 0)
                        true
                    }
                }.getOrDefault(false)
            }
    }

    private fun unmuteSounds() {
        val ctx = appContext ?: return
        val am = ctx.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        mutedStreams.forEach { stream ->
            runCatching { am.adjustStreamVolume(stream, AudioManager.ADJUST_UNMUTE, 0) }
        }
        mutedStreams = emptyList()
    }

    /** Deletes the partial text written for the unfinished phrase (only if it is still exactly before the cursor). */
    private fun removePartial(ic: android.view.inputmethod.InputConnection) {
        if (partialLength > 0) {
            val before = ic.getTextBeforeCursor(partialLength, 0)?.toString()
            if (before == null || before == lastPartialText) {
                ic.deleteSurroundingText(partialLength, 0)
            }
        }
        partialLength = 0
        lastPartialText = ""
    }

    /** "Delete the last phrase": removes the newest phrase written by voice if it is still right before the cursor. */
    private fun deleteLastPhrase(ic: android.view.inputmethod.InputConnection) {
        val last = written.lastOrNull() ?: return
        val before = ic.getTextBeforeCursor(last.length, 0)?.toString()
        if (before == last) {
            ic.deleteSurroundingText(last.length, 0)
            written.removeAt(written.size - 1)
        } else {
            // The user typed or moved the cursor meanwhile: nothing is deleted
            written.clear()
        }
    }

    private fun withTrailingSpace(text: String): String = if (text.endsWith("\n")) text else "$text "

    /** Writes the phrase being spoken: replaces what was written for it before. */
    private fun writePhrase(raw: String, final: Boolean) {
        val commands = prefs.smartbar.uiVoiceCommands.get()
        val format = prefs.smartbar.uiVoiceAutoFormat.get()
        // The words of the delete command are never written as text
        if (commands && !final && UiVoiceText.isDeletePrefix(raw)) return
        val ic = FlorisImeService.currentInputConnection()
        if (commands && final && UiVoiceText.isDeleteCommand(raw)) {
            if (ic != null) {
                ic.beginBatchEdit()
                ic.finishComposingText()
                removePartial(ic)
                deleteLastPhrase(ic)
                ic.endBatchEdit()
            } else {
                partialLength = 0
            }
            return
        }
        var text = if (commands) UiVoiceText.applyCommands(raw) else raw.trim()
        if (text.isEmpty()) return
        if (ic == null) {
            // Keep a finished phrase; it is written as soon as the field is available again
            if (final) pending = (pending ?: "") + withTrailingSpace(text)
            return
        }
        flushPending()
        ic.beginBatchEdit()
        // The keyboard may have marked the last word before the cursor as "composing"; committing text would then
        // replace that word as well. Releasing it first makes sure only our own phrase is replaced.
        ic.finishComposingText()
        // Deletes the earlier partial text only if it is still exactly before the cursor (the user may have moved
        // the cursor or typed meanwhile: then nothing of the user's own text is deleted)
        removePartial(ic)
        var before = ic.getTextBeforeCursor(12, 0)?.toString() ?: ""
        val startsWithSign = text[0] in UiVoiceText.MARKS || text[0] == '\n'
        // A sign spoken as a phrase of its own comes after the space that the last phrase ended with: remove it
        if (commands && startsWithSign && written.isNotEmpty() && written.last().endsWith(" ") && before.endsWith(" ")) {
            ic.deleteSurroundingText(1, 0)
            written[written.size - 1] = written.last().dropLast(1)
            before = before.dropLast(1)
        }
        if (format) {
            // A space between the text before the cursor and the phrase
            val prev = before.lastOrNull()
            if (prev != null && !startsWithSign && !prev.isWhitespace() && prev !in "([{«“¿¡") {
                text = " $text"
            }
            text = UiVoiceText.capitalize(text, UiVoiceText.endsSentence(before))
        }
        val out = if (final) withTrailingSpace(text) else text
        ic.commitText(out, 1)
        ic.endBatchEdit()
        lastPartialText = if (final) "" else out
        partialLength = if (final) 0 else out.length
        if (final && out.isNotBlank()) {
            written.add(out)
            if (written.size > 20) written.removeAt(0)
        }
    }

    private fun flushPending() {
        val p = pending ?: return
        val ic = FlorisImeService.currentInputConnection() ?: return
        ic.commitText(p, 1)
        pending = null
    }

    private fun playTone() {
        runCatching {
            val tone = android.media.ToneGenerator(AudioManager.STREAM_ALARM, 40)
            tone.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 70)
            handler.postDelayed({ runCatching { tone.release() } }, 300)
        }
    }

    val isActive: Boolean get() = mode != Mode.OFF

    /** Starts listening, in the language of the active keyboard language. */
    fun begin(context: Context, languageCode: String) {
        appContext = context.applicationContext
        language = when (languageCode) {
            "ar" -> "ar-SA"
            "en" -> "en-US"
            else -> languageCode
        }
        mode = Mode.LISTENING
        messageRes = null
        failures = 0
        pending = null
        written.clear()
        useOffline = prefs.smartbar.uiVoiceOffline.get()
        playReadyTone = true
        startListening(userInitiated = true)
        startWatchdog()
    }

    /** Tap on the microphone: pause, or continue. */
    fun toggle() {
        when (mode) {
            Mode.LISTENING -> {
                mode = Mode.PAUSED
                unmuteSounds()
                // Finishes the current phrase (the result is still written to the field)
                recognizer?.stopListening()
            }
            Mode.PAUSED -> {
                mode = Mode.LISTENING
                messageRes = null
                failures = 0
                playReadyTone = true
                startListening(userInitiated = true)
                startWatchdog()
            }
            Mode.OFF -> Unit
        }
    }

    /** The arrow: leaves the listening mode and brings the toolbar back. */
    fun exit() {
        if (mode == Mode.OFF) return
        mode = Mode.OFF
        messageRes = null
        handler.removeCallbacksAndMessages(null)
        busy = false
        unmuteSounds()
        partialLength = 0
        pending = null
        written.clear()
        phase = Phase.PREPARING
        recognizer?.let {
            it.cancel()
            it.destroy()
        }
        recognizer = null
    }

    /**
     * [userInitiated]: started by the user (the button, or continue after a pause): its start sound is played, and
     * the sounds are muted shortly after. The automatic restarts after each phrase are always silent.
     */
    private fun startListening(userInitiated: Boolean = false) {
        val ctx = appContext ?: return
        if (mode != Mode.LISTENING) return
        if (ctx.checkSelfPermission(Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            mode = Mode.PAUSED
            unmuteSounds()
            messageRes = R.string.ui__voice__need_permission
            runCatching {
                ctx.startActivity(
                    Intent(ctx, UiVoicePermissionActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
                )
            }
            return
        }
        if (!SpeechRecognizer.isRecognitionAvailable(ctx)) {
            mode = Mode.PAUSED
            unmuteSounds()
            messageRes = R.string.ui__voice__unavailable
            handler.removeCallbacks(watchdog)
            return
        }
        if (userInitiated) {
            handler.postDelayed({
                if (mode == Mode.LISTENING) muteSounds()
            }, 800)
        } else {
            muteSounds()
        }
        partialLength = 0
        val r = recognizer ?: createRecognizer(ctx)?.also {
            it.setRecognitionListener(listener)
            recognizer = it
        } ?: return
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, language)
            .putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 6000L)
            .putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 4000L)
            .putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, ctx.packageName)
        if (useOffline) intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
        // Android 13+: tells the recognizer that the other language (Arabic <-> English) may also be spoken
        if (android.os.Build.VERSION.SDK_INT >= 33 && !useOffline) {
            val other = if (language.startsWith("ar")) "en-US" else "ar-SA"
            intent.putExtra("android.speech.extra.ADDITIONAL_LANGUAGES", arrayOf(other))
        }
        busy = true
        phase = Phase.PREPARING
        lastEvent = android.os.SystemClock.uptimeMillis()
        r.startListening(intent)
    }

    /**
     * The recognizer for this session. "Recognize without internet" uses the on-device recognizer (Android 12+); when
     * it is not available the voice typing pauses with a message. Older Android versions only get the preference
     * extra (the recognizer may still use the network).
     */
    private fun createRecognizer(ctx: Context): SpeechRecognizer? {
        if (useOffline && android.os.Build.VERSION.SDK_INT >= 31) {
            if (!SpeechRecognizer.isOnDeviceRecognitionAvailable(ctx)) {
                pauseWithMessage(R.string.ui__voice__offline_missing)
                return null
            }
            return SpeechRecognizer.createOnDeviceSpeechRecognizer(ctx)
        }
        return SpeechRecognizer.createSpeechRecognizer(ctx)
    }

    private fun pauseWithMessage(res: Int) {
        mode = Mode.PAUSED
        busy = false
        unmuteSounds()
        messageRes = res
        handler.removeCallbacks(watchdog)
        resetRecognizer()
    }

    /** Listens again after a phrase ended (the recognizer stops by itself after a silence). */
    private fun restartSoon(delayMs: Long = 0) {
        busy = false
        phase = Phase.PREPARING
        handler.postDelayed({
            flushPending()
            if (mode == Mode.LISTENING && !busy) startListening()
        }, delayMs)
    }

    private fun firstResult(results: Bundle?): String? {
        return results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()?.takeIf { it.isNotBlank() }
    }

    private val listener = object : RecognitionListener {
        override fun onReadyForSpeech(params: Bundle?) {
            lastEvent = android.os.SystemClock.uptimeMillis()
            if (mode == Mode.LISTENING) {
                phase = Phase.READY
                if (playReadyTone) {
                    playReadyTone = false
                    playTone()
                }
            }
        }
        override fun onBeginningOfSpeech() {
            lastEvent = android.os.SystemClock.uptimeMillis()
            if (mode == Mode.LISTENING) phase = Phase.HEARING
        }
        override fun onRmsChanged(rmsdB: Float) { lastEvent = android.os.SystemClock.uptimeMillis() }
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() { if (mode == Mode.LISTENING) phase = Phase.PREPARING }
        override fun onEvent(eventType: Int, params: Bundle?) {}

        override fun onPartialResults(partialResults: Bundle?) {
            val text = firstResult(partialResults) ?: return
            writePhrase(text, final = false)
        }

        override fun onResults(results: Bundle?) {
            lastEvent = android.os.SystemClock.uptimeMillis()
            failures = 0
            val text = firstResult(results)
            // The next session is queued first (it runs right after this callback), so less speech is lost
            restartSoon()
            if (text != null) {
                writePhrase(text, final = true)
            } else {
                partialLength = 0
            }
        }

        override fun onError(error: Int) {
            // What was written for the unfinished phrase stays in the field as it is
            partialLength = 0
            busy = false
            lastEvent = android.os.SystemClock.uptimeMillis()
            if (mode != Mode.LISTENING) return
            when (error) {
                SpeechRecognizer.ERROR_NO_MATCH,
                SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> restartSoon()
                // ERROR_LANGUAGE_NOT_SUPPORTED (12) / ERROR_LANGUAGE_UNAVAILABLE (13), Android 12+: the language pack
                // of the on-device recognizer is missing
                12, 13 -> if (useOffline) {
                    pauseWithMessage(R.string.ui__voice__offline_missing)
                } else {
                    failures++
                    resetRecognizer()
                    restartSoon(minOf(300L * failures, 3000L))
                }
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> {
                    mode = Mode.PAUSED
                    unmuteSounds()
                    messageRes = R.string.ui__voice__need_permission
                }
                else -> {
                    // Busy, client, network, server...: never stop by itself; start again with a short wait
                    failures++
                    resetRecognizer()
                    restartSoon(minOf(300L * failures, 3000L))
                }
            }
        }
    }
}

/** The bar shown instead of the toolbar while the built-in voice typing is on. */
@Composable
fun UiVoiceBar(modifier: Modifier = Modifier) {
    DisposableEffect(Unit) {
        onDispose { UiVoice.exit() }
    }
    val listening = UiVoice.mode == UiVoice.Mode.LISTENING
    val phase = UiVoice.phase
    // Rings only while the recognizer is really ready / hearing; amber pill while it is getting ready
    val ready = listening && phase != UiVoice.Phase.PREPARING
    val pillShape = RoundedCornerShape(50)
    val transition = rememberInfiniteTransition(label = "voice")
    val t1 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearOutSlowInEasing), RepeatMode.Restart),
        label = "ring1",
    )
    val t2 by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1800, easing = LinearOutSlowInEasing),
            RepeatMode.Restart,
            initialStartOffset = androidx.compose.animation.core.StartOffset(900),
        ),
        label = "ring2",
    )
    val status = UiVoice.messageRes?.let { stringResource(it) }
        ?: stringResource(
            when {
                !listening -> R.string.ui__voice__paused
                phase == UiVoice.Phase.HEARING -> R.string.ui__voice__hearing
                phase == UiVoice.Phase.READY -> R.string.ui__voice__speak_now
                else -> R.string.ui__voice__preparing
            }
        )

    // The bar is the same in every language: microphone on the left, the exit arrow on the right
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(FlorisImeSizing.smartbarHeight)
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(modifier = Modifier.width(84.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                if (ready) {
                    for (t in listOf(t1, t2)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    scaleX = 1f + 0.3f * t
                                    scaleY = 1f + 0.45f * t
                                    alpha = 0.7f * (1f - t)
                                }
                                .border(3.dp, VoiceGreen, pillShape),
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(pillShape)
                        .background(
                            when {
                                !listening -> VoiceGrey
                                ready -> VoiceGreen
                                else -> VoiceAmber
                            }
                        )
                        .clickable { UiVoice.toggle() },
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ui_icon_voice),
                        contentDescription = null,
                        modifier = Modifier.height(FlorisImeSizing.smartbarHeight * 0.5f),
                        colorFilter = ColorFilter.tint(Color.White),
                    )
                }
            }
            Box(modifier = Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                SnyggText(elementName = FlorisImeUi.SmartbarCandidateWordText.elementName, text = status)
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .size(FlorisImeSizing.smartbarHeight - 10.dp)
                    .clip(CircleShape)
                    .background(VoiceGrey)
                    .clickable { UiVoice.exit() },
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White)
            }
        }
    }
}
