package dev.cadence.app.ui

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import dev.cadence.app.data.AppDatabase
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskRepository
import dev.cadence.app.data.TaskStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

private data class DayKey(val date: LocalDate, val zone: ZoneId)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = application.getSharedPreferences("cadence_settings", 0)
    private val repository = TaskRepository(application, AppDatabase.getInstance(application).taskDao())
    private val day = callbackFlow {
        var midnightJob: Job? = null
        fun refresh(): Unit {
            val zone = ZoneId.systemDefault()
            val today = LocalDate.now(zone)
            trySend(DayKey(today, zone))
            midnightJob?.cancel()
            val next = today.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
            midnightJob = launch { delay((next - System.currentTimeMillis()).coerceAtLeast(1)); refresh() }
        }
        val receiver = object : BroadcastReceiver() { override fun onReceive(context: Context, intent: Intent) { refresh() } }
        val filter = IntentFilter().apply { addAction(Intent.ACTION_TIME_CHANGED); addAction(Intent.ACTION_TIMEZONE_CHANGED); addAction(Intent.ACTION_DATE_CHANGED) }
        ContextCompat.registerReceiver(application, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        refresh()
        awaitClose { midnightJob?.cancel(); application.unregisterReceiver(receiver) }
    }.distinctUntilChanged()
    val tasks = day.flatMapLatest { repository.observeDay(it.date, it.zone) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val activeTasks = repository.observeActive().map<List<TaskEntity>, List<TaskEntity>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val historyTasks = repository.observeHistory().map<List<TaskEntity>, List<TaskEntity>?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    fun reportsFor(id: String) = repository.observeReports(id)
    val taskDraft = TaskDraftController(viewModelScope, repository)
    val reflection = day.flatMapLatest { repository.observeReflection(it.date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val error = kotlinx.coroutines.flow.MutableStateFlow<String?>(null)
    val spokenRemindersEnabled: Boolean get() = prefs.getBoolean("spoken_reminders_enabled", true)
    fun setSpokenRemindersEnabled(enabled: Boolean) { prefs.edit().putBoolean("spoken_reminders_enabled", enabled).apply() }
    private fun runAction(block: suspend () -> Unit) = viewModelScope.launch {
        try { error.value = null; block() } catch (e: Exception) { if (e is kotlinx.coroutines.CancellationException) throw e; error.value = e.message ?: "Could not save. Please try again." }
    }
    fun transition(id: String, status: TaskStatus) = runAction { if (!repository.transition(id, status)) error.value = "Task changed. Please try again." }
    fun completeWithReport(id: String, text: String) = runAction {
        if (!repository.completeWithReport(id, text)) error.value = "Task changed. Your report was not saved; please try again."
    }
    fun deleteTask(id: String, onDeleted: () -> Unit) = runAction {
        error.value = repository.deleteTask(id)
        onDeleted()
    }
    fun retryReminder(id: String) = runAction {
        if (!repository.retryReminder(id)) error.value = "Reminder changed. Please try again."
    }
    init {
        viewModelScope.launch {
            try { repository.recoverAlarmsOnStart(System.currentTimeMillis()) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (_: Exception) { error.value = "Could not recover reminders." }
            while (true) {
                try { repository.recoverInterruptedClaims(System.currentTimeMillis()) }
                catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (_: Exception) { error.value = "Could not check interrupted reminders." }
                delay(60_000L)
            }
        }
    }
    fun saveReflection(text: String) = runAction { repository.saveReflection(LocalDate.now(), text) }
    fun rescheduleOneHour(id: String) = runAction { repository.rescheduleOneHour(id) }
    fun rescheduleTenMinutes(id: String) = runAction { repository.transition(id, TaskStatus.RESCHEDULED, System.currentTimeMillis() + 10 * 60_000L) }
    fun reopenTomorrow(id: String) = runAction { repository.reopenForTomorrow(id) }
}
