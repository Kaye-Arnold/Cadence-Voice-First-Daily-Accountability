package dev.cadence.app.ui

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
import dev.cadence.app.domain.ParsedSpokenTask
import dev.cadence.app.domain.SpokenTaskParser
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(
    tasks: List<TaskEntity>,
    speechText: String,
    onSpeechTextConsumed: () -> Unit,
    speechTarget: String,
    onVoice: (String) -> Unit,
    onDraftTitle: (String) -> Unit,
    onDraftTime: (Long) -> Unit,
    onVoiceParsed: (ParsedSpokenTask?) -> Unit,
    onBrowse: () -> Unit,
    onTransition: (String, TaskStatus) -> Unit,
    onRescheduleTenMinutes: (String) -> Unit,
    onSetup: () -> Unit,
    onWrapUp: () -> Unit
) {
    androidx.compose.runtime.LaunchedEffect(speechText, speechTarget) {
        if (speechText.isNotBlank() && speechTarget == "plan") {
            val parsed = SpokenTaskParser.parse(speechText)
            if (parsed != null) {
                onDraftTitle(parsed.title)
                parsed.scheduledTimeMillis?.let(onDraftTime)
            } else {
                onDraftTitle(speechText)
            }
            onVoiceParsed(parsed)
            onSpeechTextConsumed()
            onBrowse()
        }
    }
    val zone = ZoneId.systemDefault()
    val now = System.currentTimeMillis()
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    // The hero and quick check-in always describe the same next active task.
    val nextTask = tasks.asSequence()
        .filter { it.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) }
        .minByOrNull { it.scheduledTime }
    val laterToday = tasks.filter { task ->
        task.id != nextTask?.id && task.status !in setOf(TaskStatus.COMPLETED, TaskStatus.SKIPPED) &&
            Instant.ofEpochMilli(task.scheduledTime).atZone(zone).toLocalDate() == today && task.scheduledTime > now
    }.sortedBy { it.scheduledTime }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(DateTimeFormatter.ofPattern("EEEE · MMM d").format(Instant.ofEpochMilli(now).atZone(zone)).uppercase(),
                style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("ONE STEP AT A TIME", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }

        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant), shape = RoundedCornerShape(22.dp)) {
            Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("YOUR NEXT MOVE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    if (nextTask != null) {
                        val nextAt = Instant.ofEpochMilli(nextTask.scheduledTime).atZone(zone)
                        val timeLabel = when {
                            nextTask.scheduledTime <= now -> "OVERDUE · ${DateTimeFormatter.ofPattern("h:mm a").format(nextAt)}"
                            nextAt.toLocalDate() == today -> DateTimeFormatter.ofPattern("h:mm a").format(nextAt)
                            else -> DateTimeFormatter.ofPattern("EEE · h:mm a").format(nextAt)
                        }
                        Text(timeLabel.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Text(
                    nextTask?.title?.uppercase() ?: "CHOOSE ONE MEANINGFUL THING.",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (nextTask == null) {
                    Text("Your plan is open. Add one small move when you are ready.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(onClick = onBrowse) { Text("Plan a task") }
                } else {
                    Surface(color = MaterialTheme.colorScheme.surface.copy(alpha = 0.56f), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("QUICK CHECK-IN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(
                                when (nextTask.status) {
                                    TaskStatus.PENDING -> "Ready to begin ${nextTask.title}?"
                                    TaskStatus.IN_PROGRESS -> "Your move is in progress. Pick it back up when you are ready."
                                    else -> "Your next move is ${nextTask.title}."
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            if (nextTask.status == TaskStatus.PENDING) {
                                Button(
                                    onClick = { onTransition(nextTask.id, TaskStatus.IN_PROGRESS) },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("I'M READY") }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilledTonalButton(
                                        onClick = { onRescheduleTenMinutes(nextTask.id) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("NEED 10M") }
                                    OutlinedButton(
                                        onClick = { onTransition(nextTask.id, TaskStatus.SKIPPED) },
                                        modifier = Modifier.weight(1f)
                                    ) { Text("SKIP") }
                                }
                            } else if (nextTask.status == TaskStatus.IN_PROGRESS) {
                                Button(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text("CONTINUE IN LOOP") }
                            }
                        }
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = { onVoice("plan") },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface
                )
            ) { Text("SPEAK TO ADD A TASK") }
            Text("On-device speech when available · review before adding · type anytime", modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("LATER TODAY", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${laterToday.size} scheduled", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            TextButton(onClick = onWrapUp) { Text("Reflect") }
        }
        if (laterToday.isEmpty()) {
            Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(20.dp)) {
                Text("Nothing else scheduled today. Take the day one step at a time.", Modifier.padding(18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column {
                    laterToday.forEachIndexed { index, task ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(task.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    DateTimeFormatter.ofPattern("h:mm a").format(Instant.ofEpochMilli(task.scheduledTime).atZone(zone)).uppercase() + " · " + task.status.name.lowercase().replace('_', ' '),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text("◷", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                        }
                        if (index < laterToday.lastIndex) androidx.compose.material3.HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            }
        }
        OutlinedButton(onClick = onBrowse, modifier = Modifier.fillMaxWidth()) { Text("OPEN FULL PLAN · UPCOMING & HISTORY") }
        TextButton(onClick = onSetup, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Reminder & device setup") }
        Spacer(Modifier.height(18.dp))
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
