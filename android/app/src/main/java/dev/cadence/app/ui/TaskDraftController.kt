package dev.cadence.app.ui

import dev.cadence.app.data.TaskDraft
import dev.cadence.app.data.TaskDraftStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class TaskDraftUiState(
    val draft: TaskDraft,
    val loading: Boolean = true,
    val saving: Boolean = false,
    val message: String? = null
)

/** All edits and submits are ordered; an unsuccessful save never clears the editor. */
class TaskDraftController(
    scope: CoroutineScope,
    private val store: TaskDraftStore,
    private val now: () -> Long = System::currentTimeMillis
) {
    private sealed interface Command {
        data object Load : Command
        data class Persist(val draft: TaskDraft) : Command
        data class Submit(val draft: TaskDraft) : Command
    }
    private fun emptyDraft() = TaskDraft(title = "", scheduledTime = now() + 60 * 60_000L)
    private val commands = Channel<Command>(Channel.UNLIMITED)
    private val mutableState = MutableStateFlow(TaskDraftUiState(emptyDraft()))
    val state = mutableState.asStateFlow()

    init {
        scope.launch {
            for (command in commands) {
                try {
                    when (command) {
                        Command.Load -> mutableState.value = TaskDraftUiState(store.loadDraft() ?: emptyDraft(), loading = false)
                        is Command.Persist -> store.saveDraft(command.draft)
                        is Command.Submit -> {
                            // Re-persist the exact snapshot in case a previous edit failed to write.
                            store.saveDraft(command.draft)
                            val warning = store.createFromDraft(command.draft)
                            mutableState.value = TaskDraftUiState(emptyDraft(), loading = false, message = warning)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    val message = when (command) {
                        Command.Load -> "Could not load your saved draft. Retry before editing."
                        is Command.Persist -> "Could not store draft on this device. Your text remains here; try saving again."
                        is Command.Submit -> e.message ?: "Could not save task. Your draft is still here."
                    }
                    mutableState.value = mutableState.value.copy(
                        loading = command is Command.Load, saving = if (command is Command.Persist) mutableState.value.saving else false, message = message
                    )
                }
            }
        }
        commands.trySend(Command.Load)
    }

    fun retryLoad() {
        if (mutableState.value.loading) commands.trySend(Command.Load)
    }

    fun updateTitle(title: String) = update { it.copy(title = title.take(120)) }
    fun updateTime(time: Long) = update { it.copy(scheduledTime = time) }
    private fun update(change: (TaskDraft) -> TaskDraft) {
        val current = mutableState.value
        if (current.loading || current.saving) return
        val next = change(current.draft)
        mutableState.value = current.copy(draft = next, message = null)
        commands.trySend(Command.Persist(next))
    }

    fun submit() {
        val current = mutableState.value
        if (current.loading || current.saving) return
        val message = when {
            current.draft.title.isBlank() -> "Task title cannot be empty."
            current.draft.scheduledTime <= now() -> "Choose a time in the future."
            else -> null
        }
        if (message != null) {
            mutableState.value = current.copy(message = message)
            return
        }
        mutableState.value = current.copy(saving = true, message = null)
        commands.trySend(Command.Submit(current.draft))
    }
}
