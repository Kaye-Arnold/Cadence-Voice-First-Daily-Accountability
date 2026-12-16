package dev.cadence.app.service

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.coroutines.resume

sealed interface SpeechResult {
    data class Recognized(val text: String) : SpeechResult
    data class Failed(val issue: SpeechIssue) : SpeechResult
}

enum class SpeechIssue {
    UNAVAILABLE,
    NO_MATCH,
    TIMED_OUT,
    PERMISSION_DENIED,
    LANGUAGE_UNAVAILABLE,
    SERVICE_ERROR
}

/** Offline-only, one-turn dictation. It never saves a task or sends audio to a hosted service. */
class SpeechService(private val context: Context) {
    suspend fun listenForCommand(): SpeechResult {
        return withTimeoutOrNull(TIMEOUT_MS) {
            if (!SpeechRecognizer.isRecognitionAvailable(context) ||
                !SpeechRecognizer.isOnDeviceRecognitionAvailable(context)
            ) return@withTimeoutOrNull SpeechResult.Failed(SpeechIssue.UNAVAILABLE)

            suspendCancellableCoroutine { continuation ->
                val recognizer = try {
                    SpeechRecognizer.createOnDeviceSpeechRecognizer(context)
                } catch (_: Exception) {
                    continuation.resume(SpeechResult.Failed(SpeechIssue.UNAVAILABLE))
                    return@suspendCancellableCoroutine
                }
                val finished = AtomicBoolean(false)
                fun finish(value: SpeechResult) {
                    if (finished.compareAndSet(false, true)) {
                        runCatching { recognizer.cancel() }
                        recognizer.destroy()
                        if (continuation.isActive) continuation.resume(value)
                    }
                }
                continuation.invokeOnCancellation {
                    if (finished.compareAndSet(false, true)) {
                        runCatching { recognizer.cancel() }
                        recognizer.destroy()
                    }
                }
                recognizer.setRecognitionListener(object : RecognitionListener {
                    override fun onReadyForSpeech(params: Bundle?) = Unit
                    override fun onBeginningOfSpeech() = Unit
                    override fun onRmsChanged(rmsdB: Float) = Unit
                    override fun onBufferReceived(buffer: ByteArray?) = Unit
                    override fun onEndOfSpeech() = Unit
                    override fun onError(error: Int) = finish(error.toIssue())
                    override fun onResults(results: Bundle?) {
                        val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                            ?.firstOrNull()?.trim().orEmpty()
                        finish(if (text.isBlank()) SpeechResult.Failed(SpeechIssue.NO_MATCH) else SpeechResult.Recognized(text))
                    }
                    override fun onPartialResults(partialResults: Bundle?) = Unit
                    override fun onEvent(eventType: Int, params: Bundle?) = Unit
                })
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                    putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault().toLanguageTag())
                    putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE, true)
                    putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
                    putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                    putExtra(RecognizerIntent.EXTRA_PROMPT, "Say a task and when, or dictate a note")
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 1_000L)
                    putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 1_000L)
                }
                try {
                    recognizer.startListening(intent)
                } catch (_: SecurityException) {
                    finish(SpeechResult.Failed(SpeechIssue.PERMISSION_DENIED))
                } catch (_: Exception) {
                    finish(SpeechResult.Failed(SpeechIssue.SERVICE_ERROR))
                }
            }
        } ?: SpeechResult.Failed(SpeechIssue.TIMED_OUT)
    }

    private fun Int.toIssue(): SpeechResult.Failed = SpeechResult.Failed(
        when (this) {
            SpeechRecognizer.ERROR_SPEECH_TIMEOUT, SpeechRecognizer.ERROR_NO_MATCH -> SpeechIssue.NO_MATCH
            SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> SpeechIssue.PERMISSION_DENIED
            SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> SpeechIssue.LANGUAGE_UNAVAILABLE
            else -> SpeechIssue.SERVICE_ERROR
        }
    )

    companion object { const val TIMEOUT_MS = 10_000L }
}
