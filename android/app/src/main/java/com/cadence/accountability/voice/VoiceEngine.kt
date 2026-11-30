package com.cadence.accountability.voice

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.os.Build
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.os.Bundle
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

object VoiceEngine {
    /** Best-effort speech; notifications are posted independently even if TTS fails. */
    suspend fun speak(context: Context, text: String): Boolean = withTimeoutOrNull(4000) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        if (audio.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) return@withTimeoutOrNull false
        suspendCancellableCoroutine { continuation ->
            var tts: TextToSpeech? = null
            fun finish(ok: Boolean) {
                tts?.shutdown()
                if (continuation.isActive) continuation.resume(ok)
            }
            try {
                tts = TextToSpeech(context.applicationContext) { status ->
                    val engine = tts
                    if (status != TextToSpeech.SUCCESS || engine == null ||
                        engine.setLanguage(Locale.getDefault()) < TextToSpeech.LANG_AVAILABLE) {
                        finish(false)
                    } else {
                        engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(id: String?) = Unit
                            override fun onDone(id: String?) = finish(true)
                            @Deprecated("Deprecated in Java") override fun onError(id: String?) = finish(false)
                        })
                        if (engine.speak(text, TextToSpeech.QUEUE_FLUSH, null, "prompt") == TextToSpeech.ERROR) finish(false)
                    }
                }
                continuation.invokeOnCancellation { tts?.stop(); tts?.shutdown() }
            } catch (_: Exception) { finish(false) }
        }
    } ?: false

    /** On-device recognition only. Null signals immediate inline-text fallback. Call on main. */
    @android.annotation.SuppressLint("MissingPermission") // Caller checks RECORD_AUDIO before invoking.
    suspend fun recognize(context: Context): String? = withTimeoutOrNull(4000) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return@withTimeoutOrNull null
        val available = try { SpeechRecognizer.isOnDeviceRecognitionAvailable(context) }
            catch (_: Exception) { false }
        if (!available) return@withTimeoutOrNull null
        suspendCancellableCoroutine { continuation ->
            var recognizer: SpeechRecognizer? = null
            fun finish(value: String?) {
                recognizer?.destroy()
                if (continuation.isActive) continuation.resume(value)
            }
            try {
                recognizer = SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                recognizer?.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = Unit
                    override fun onBeginningOfSpeech() = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() = Unit
                    override fun onError(error: Int) = finish(null)
                    override fun onResults(results: Bundle?) = finish(results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull())
                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
                continuation.invokeOnCancellation { recognizer?.cancel(); recognizer?.destroy() }
                recognizer?.startListening(Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                })
            } catch (_: Exception) { finish(null) }
        }
    }
}
