package dev.cadence.app.ui

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.domain.BriefingGenerator
import java.text.DateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Date

@Composable
fun DashboardScreen(
    tasks: List<TaskEntity>,
    speechText: String,
    onSpeechTextConsumed: () -> Unit,
    speechTarget: String,
    onVoice: (String) -> Unit,
    draftState: TaskDraftUiState,
    onDraftTitle: (String) -> Unit,
    onDraftTime: (Long) -> Unit,
    onSaveDraft: () -> Unit,
    onRetryDraftLoad: () -> Unit,
    onBrowse: () -> Unit,
    onHistory: (TaskEntity) -> Unit,
    reportDrafts: Map<String, String>,
    onReportDraftChange: (String, String) -> Unit,
    onComplete: (String, String) -> Unit,
    onRetryReminder: (String) -> Unit,
    onDelete: (String) -> Unit,
    onTransition: (String, TaskStatus) -> Unit,
    onReschedule: (String) -> Unit,
    onRescheduleTenMinutes: (String) -> Unit,
    onReopen: (String) -> Unit,
    onSetup: () -> Unit,
    onWrapUp: () -> Unit
) {
    val draft = draftState.draft.title
    val scheduled = draftState.draft.scheduledTime
    val context = LocalContext.current
    androidx.compose.runtime.LaunchedEffect(speechText) {
        if (speechText.isNotBlank() && speechTarget == "plan") {
            onDraftTitle(speechText)
            onSpeechTextConsumed()
        }
    }
    val active = tasks.count { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }
    val done = tasks.count { it.status == TaskStatus.COMPLETED }
    // The hero and the check-in always describe the same task.
    val nextTask = tasks.firstOrNull { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("CADENCE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text("Make today count.", style = MaterialTheme.typography.headlineLarge)
                Text(DateTimeFormatter.ofPattern("EEEE, d MMMM").format(Instant.now().atZone(ZoneId.systemDefault())), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("$done / ${tasks.size}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("completed", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer), shape = RoundedCornerShape(28.dp)) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("YOUR NEXT MOVE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(
                    nextTask?.title ?: "Choose one meaningful thing.",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text("$active active ${if (active == 1) "task" else "tasks"} · progress without punishment", color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text(BriefingGenerator.morning(tasks), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Add a task", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = draft,
                onValueChange = onDraftTitle,
                enabled = !draftState.loading && !draftState.saving,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("What needs your attention?") },
                placeholder = { Text("e.g. Review lecture notes") }
            )
            OutlinedButton(enabled = !draftState.loading && !draftState.saving, onClick = {
                val cal = Calendar.getInstance().apply { timeInMillis = scheduled }
                DatePickerDialog(context, { _, year, month, day ->
                    cal.set(year, month, day)
                    TimePickerDialog(context, { _, hour, minute ->
                        cal.set(Calendar.HOUR_OF_DAY, hour); cal.set(Calendar.MINUTE, minute)
                        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                        onDraftTime(cal.timeInMillis)
                    }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE),
                        android.text.format.DateFormat.is24HourFormat(context)).show()
                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
            }) { Text("When: ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(scheduled))}") }
            draftState.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (draftState.loading && draftState.message != null) TextButton(onClick = onRetryDraftLoad) { Text("Retry loading draft") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = onSaveDraft, enabled = !draftState.loading && !draftState.saving && draft.isNotBlank()) {
                    Text(if (draftState.saving) "Saving…" else "Add task")
                }
                OutlinedButton(onClick = { onVoice("plan") }, enabled = !draftState.loading && !draftState.saving) { Text("● Speak") }
            }
            Text("Voice uses the on-device recognizer when available. Text entry is always available.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        nextTask?.takeIf { it.status == TaskStatus.PENDING }?.let { task ->
            CheckInCard(
                task = task,
                onReady = { onTransition(task.id, TaskStatus.IN_PROGRESS) },
                onPause = { onRescheduleTenMinutes(task.id) },
                onSkip = { onTransition(task.id, TaskStatus.SKIPPED) }
            )
        }

        OutlinedButton(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text("Upcoming, overdue & history") }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Text("Today's rhythm", style = MaterialTheme.typography.titleLarge)
            TextButton(onClick = onWrapUp) { Text("Wrap up") }
        }
        if (tasks.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(20.dp)) {
                Text("Nothing scheduled yet. Add one task above; it stays on this device.", Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            tasks.forEach { task ->
                key(task.id) {
                    TaskCard(task, onTransition, onReschedule, onReopen, speechText, speechTarget, onSpeechTextConsumed, onVoice, onComplete, onRetryReminder, onHistory, reportDrafts, onReportDraftChange, onDelete)
                }
            }
        }
        TextButton(onClick = onSetup, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Reminder & device setup") }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun CheckInCard(task: TaskEntity, onReady: () -> Unit, onPause: () -> Unit, onSkip: () -> Unit) {
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("QUICK CHECK-IN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Text("Ready to begin ${task.title}?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onTertiaryContainer)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onReady) { Text("I'm ready") }
                FilledTonalButton(onClick = onPause) { Text("Need 10m") }
                TextButton(onClick = onSkip) { Text("Skip") }
            }
        }
    }
}

@Composable
internal fun TaskCard(
    task: TaskEntity,
    onTransition: (String, TaskStatus) -> Unit,
    onReschedule: (String) -> Unit,
    onReopen: (String) -> Unit,
    speechText: String,
    speechTarget: String,
    onSpeechTextConsumed: () -> Unit,
    onVoice: (String) -> Unit,
    onComplete: (String, String) -> Unit,
    onRetryReminder: (String) -> Unit,
    onHistory: (TaskEntity) -> Unit,
    reportDrafts: Map<String, String>,
    onReportDraftChange: (String, String) -> Unit,
    onDelete: (String) -> Unit
) {
    var showDeleteConfirmation by rememberSaveable(task.id) { mutableStateOf(false) }
    val report = reportDrafts[task.id] ?: task.reportText.orEmpty()
    androidx.compose.runtime.LaunchedEffect(speechText, speechTarget) {
        if (speechText.isNotBlank() && speechTarget == "report:${task.id}") {
            onReportDraftChange(task.id, speechText); onSpeechTextConsumed()
        }
    }
    val time = DateTimeFormatter.ofPattern("EEE, d MMM yyyy · h:mm a").format(Instant.ofEpochMilli(task.scheduledTime).atZone(ZoneId.systemDefault()))
    Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(Modifier.weight(1f)) {
                    Text(task.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text("$time · ${task.category}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(task.status.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            if (task.status == TaskStatus.IN_PROGRESS) {
                OutlinedTextField(value = report, onValueChange = { onReportDraftChange(task.id, it) }, label = { Text("How did it go?") }, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { onVoice("report:${task.id}") }) { Text("Speak report") }
                }
            }
            if (task.status == TaskStatus.COMPLETED && task.reportText != null) {
                Text("Report: ${task.reportText}", style = MaterialTheme.typography.bodyMedium)
            }
            if (task.status in setOf(TaskStatus.PENDING, TaskStatus.SNOOZED, TaskStatus.RESCHEDULED)) {
                val label = when (task.reminderState) {
                    "CLAIMED" -> "Reminder claimed; notification outcome pending."
                    "SUBMITTED" -> "Notification submitted to Android; visibility is not guaranteed."
                    "UNAVAILABLE" -> "Notification unavailable. Check app and channel settings."
                    "RECOVERY" -> "Reminder interrupted; awaiting recovery."
                    "MISSED" -> "Reminder missed while the device was unavailable."
                    "LEGACY_UNKNOWN" -> "Earlier reminder outcome is unknown."
                    else -> ""
                }
                if (label.isNotEmpty()) Text(label, style = MaterialTheme.typography.bodySmall)
                if (task.reminderState in setOf("UNAVAILABLE", "RECOVERY", "MISSED", "LEGACY_UNKNOWN"))
                    TextButton(onClick = { onRetryReminder(task.id) }) { Text("Retry reminder") }
            }
            TextButton(onClick = { onHistory(task) }) { Text("Report history") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                when (task.status) {
                    TaskStatus.PENDING -> {
                        Button(onClick = { onTransition(task.id, TaskStatus.IN_PROGRESS) }) { Text("Start") }
                        FilledTonalButton(onClick = { onReschedule(task.id) }) { Text("+1 hour") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.IN_PROGRESS -> {
                        Button(onClick = { onComplete(task.id, report) }) { Text("Done") }
                        FilledTonalButton(onClick = { onTransition(task.id, TaskStatus.SNOOZED) }) { Text("Snooze 10m") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.SNOOZED, TaskStatus.RESCHEDULED -> {
                        Button(onClick = { onTransition(task.id, TaskStatus.IN_PROGRESS) }) { Text("Start") }
                        TextButton(onClick = { onTransition(task.id, TaskStatus.SKIPPED) }) { Text("Skip") }
                    }
                    TaskStatus.COMPLETED, TaskStatus.SKIPPED -> {
                        OutlinedButton(onClick = { onReopen(task.id) }) { Text("Reopen tomorrow") }
                    }
                }
            }
            TextButton(
                onClick = { showDeleteConfirmation = true },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete task") }
        }
    }
    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            title = { Text("Delete this task?") },
            text = { Text("\"${task.title}\" and its saved report history will be permanently deleted from this device. Its reminder will be cancelled.") },
            confirmButton = {
                TextButton(
                    onClick = { showDeleteConfirmation = false; onDelete(task.id) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeleteConfirmation = false }) { Text("Keep task") } }
        )
    }
}
