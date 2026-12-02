package dev.cadence.app.service

/** Conservative gate: unknown DND policy or muted audio means no speech. */
object SpeechPolicy {
    fun permitsSpeech(enabled: Boolean, normalRinger: Boolean, audible: Boolean,
                      policyAccess: Boolean, interruptionsAllowed: Boolean): Boolean =
        enabled && normalRinger && audible && policyAccess && interruptionsAllowed
}
