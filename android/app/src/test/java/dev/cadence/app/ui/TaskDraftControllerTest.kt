package dev.cadence.app.ui

import dev.cadence.app.data.TaskDraft
import dev.cadence.app.data.TaskDraftStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.*
import org.junit.Test

class TaskDraftControllerTest {
    private class FakeStore(var saved: TaskDraft? = null) : TaskDraftStore {
        var failLoad = false
        var failWrite = false
        var failCreate = false
        var warning: String? = null
        var creates = 0
        override suspend fun loadDraft(): TaskDraft? {
            if (failLoad) error("load failed")
            return saved
        }
        override suspend fun saveDraft(draft: TaskDraft) {
            if (failWrite) error("write failed")
            saved = draft
        }
        override suspend fun createFromDraft(draft: TaskDraft): String? {
            if (failCreate) error("create failed")
            check(saved == draft)
            creates++
            saved = null
            return warning
        }
    }
    private suspend fun TaskDraftController.await(predicate: (TaskDraftUiState) -> Boolean) =
        withTimeout(2_000) { state.first(predicate) }

    @Test fun failedSaveRetainsTextAndTimeAndCanBeRetried() = runBlocking {
        val scope = CoroutineScope(coroutineContext + SupervisorJob())
        try {
            val store = FakeStore()
            val controller = TaskDraftController(scope, store) { 1_000L }
            controller.await { !it.loading }
            controller.updateTitle("Keep this")
            controller.updateTime(5_000)
            store.failCreate = true
            controller.submit()
            val failed = controller.await { !it.saving && it.message == "create failed" }
            assertEquals("Keep this", failed.draft.title)
            assertEquals(5_000L, failed.draft.scheduledTime)
            assertEquals(failed.draft, store.saved)
            assertEquals(0, store.creates)
            store.failCreate = false
            controller.submit()
            controller.submit() // ignored while saving
            controller.await { !it.saving && it.draft.title.isEmpty() }
            assertEquals(1, store.creates)
            assertNull(store.saved)
        } finally { scope.cancel() }
    }

    @Test fun draftRestoresAndLoadFailureDoesNotOverwriteStoredDraft() = runBlocking {
        val scope = CoroutineScope(coroutineContext + SupervisorJob())
        try {
            val original = TaskDraft(title = "Recovered", scheduledTime = 9_000)
            val store = FakeStore(original).apply { failLoad = true }
            val controller = TaskDraftController(scope, store) { 1_000L }
            controller.await { it.loading && it.message != null }
            controller.updateTitle("Must not replace saved draft")
            assertEquals(original, store.saved)
            store.failLoad = false
            controller.retryLoad()
            assertEquals(original, controller.await { !it.loading }.draft)
        } finally { scope.cancel() }
    }

    @Test fun validationAndStorageErrorsKeepTheDraft() = runBlocking {
        val scope = CoroutineScope(coroutineContext + SupervisorJob())
        try {
            val store = FakeStore()
            val controller = TaskDraftController(scope, store) { 1_000L }
            controller.await { !it.loading }
            controller.updateTitle("Draft")
            controller.updateTime(1_000)
            controller.submit()
            assertEquals("Choose a time in the future.", controller.state.value.message)
            store.failWrite = true
            controller.updateTime(2_000)
            controller.submit()
            val failed = controller.await { !it.saving && it.message == "write failed" }
            assertEquals("Draft", failed.draft.title)
            assertEquals(2_000L, failed.draft.scheduledTime)
            assertEquals(0, store.creates)
        } finally { scope.cancel() }
    }

    @Test fun schedulingWarningDoesNotInviteDuplicateTaskCreation() = runBlocking {
        val scope = CoroutineScope(coroutineContext + SupervisorJob())
        try {
            val store = FakeStore().apply { warning = "Task saved; reminder needs recovery" }
            val controller = TaskDraftController(scope, store) { 1_000L }
            controller.await { !it.loading }
            controller.updateTitle("Saved")
            controller.submit()
            val state = controller.await { it.message == store.warning }
            assertEquals("", state.draft.title)
            assertEquals(1, store.creates)
        } finally { scope.cancel() }
    }
}
