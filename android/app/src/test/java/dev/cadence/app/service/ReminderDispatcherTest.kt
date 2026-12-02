package dev.cadence.app.service

import dev.cadence.app.data.TaskEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ReminderDispatcherTest {
    @Test fun speechPathRunsForEitherNotificationOutcome() = runBlocking {
        val task = TaskEntity(id = "one", title = "Task", scheduledTime = 100)
        for (outcome in PromptOutcome.entries) for (speechPermitted in listOf(false, true)) {
            var speechChecks = 0
            var spoken = 0
            val dispatcher = ReminderDispatcher(
                deliver = { _, _, _ -> ReminderResult(task, outcome) },
                announce = {
                    assertEquals(task, it)
                    speechChecks++
                    if (SpeechPolicy.permitsSpeech(speechPermitted, true, true, true, true)) spoken++
                }
            )
            assertEquals(outcome, dispatcher.dispatch(task.id, 100, 101)!!.notificationOutcome)
            assertEquals(1, speechChecks)
            assertEquals(if (speechPermitted) 1 else 0, spoken)
        }
    }

    @Test fun speechPolicyRespectsEverySuppressionCondition() {
        assertTrue(SpeechPolicy.permitsSpeech(true, true, true, true, true))
        assertFalse(SpeechPolicy.permitsSpeech(false, true, true, true, true))
        assertFalse(SpeechPolicy.permitsSpeech(true, false, true, true, true))
        assertFalse(SpeechPolicy.permitsSpeech(true, true, false, true, true))
        assertFalse(SpeechPolicy.permitsSpeech(true, true, true, false, true))
        assertFalse(SpeechPolicy.permitsSpeech(true, true, true, true, false))
    }

    @Test fun rejectedClaimNeverAttemptsSpeech() = runBlocking {
        var speechChecks = 0
        val dispatcher = ReminderDispatcher(deliver = { _, _, _ -> null }, announce = { speechChecks++ })
        assertNull(dispatcher.dispatch("one", 100, 101))
        assertEquals(0, speechChecks)
    }
}
