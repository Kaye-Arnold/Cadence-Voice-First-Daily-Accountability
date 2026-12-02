package dev.cadence.app.service

import android.content.Context
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import dev.cadence.app.data.TaskEntity
import java.util.Locale

/** Best-effort speech independent of notification submission. Never proves user receipt. */
class TtsService(private val context: Context) {
    private val handler = Handler(Looper.getMainLooper())
    private var engine: TextToSpeech? = null
    private var closed = false
    private val initTimeout = Runnable { release() }
    private val totalTimeout = Runnable { release() }

    fun announce(task: TaskEntity) {
        val prefs = context.getSharedPreferences("cadence_settings", Context.MODE_PRIVATE)
        val audio = context.getSystemService(AudioManager::class.java) ?: return
        val notifications = context.getSystemService(android.app.NotificationManager::class.java) ?: return
        val policyAccess = notifications.isNotificationPolicyAccessGranted
        if (!SpeechPolicy.permitsSpeech(
                enabled = prefs.getBoolean("spoken_reminders_enabled", true),
                normalRinger = audio.ringerMode == AudioManager.RINGER_MODE_NORMAL,
                audible = audio.getStreamVolume(AudioManager.STREAM_MUSIC) > 0,
                policyAccess = policyAccess,
                interruptionsAllowed = policyAccess && notifications.currentInterruptionFilter == android.app.NotificationManager.INTERRUPTION_FILTER_ALL
            )) return
        handler.postDelayed(initTimeout, 2500)
        handler.postDelayed(totalTimeout, 15000)
        try {
            engine = TextToSpeech(context.applicationContext) { status ->
                try {
                handler.removeCallbacks(initTimeout)
                val tts = engine
                if (closed || status != TextToSpeech.SUCCESS || tts == null) { release(); return@TextToSpeech }
                val voice = tts.voices?.firstOrNull { it.locale.language == Locale.getDefault().language && !it.isNetworkConnectionRequired }
                if (voice == null || tts.setVoice(voice) == TextToSpeech.ERROR) { release(); return@TextToSpeech }
                tts.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) = Unit
                    override fun onDone(utteranceId: String?) { handler.post { release() } }
                    @Deprecated("Deprecated in Java") override fun onError(utteranceId: String?) { handler.post { release() } }
                })
                if (tts.speak("It is time for ${task.title}", TextToSpeech.QUEUE_FLUSH, null, task.id) == TextToSpeech.ERROR) release()
                } catch (_: Exception) { release() }
            }
        } catch (_: Exception) { release() }
    }
    private fun release() {
        if (closed) return
        closed = true
        handler.removeCallbacks(initTimeout)
        handler.removeCallbacks(totalTimeout)
        runCatching { engine?.stop(); engine?.shutdown() }
        engine = null
    }
}
