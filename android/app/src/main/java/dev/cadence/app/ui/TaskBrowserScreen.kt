package dev.cadence.app.ui

import androidx.activity.compose.BackHandler
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.AssistChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskReport
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.domain.TaskVisibility
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun TaskBrowserScreen(
    active: List<TaskEntity>?, history: List<TaskEntity>?, speechText: String, speechTarget: String,
    onSpeechTextConsumed: () -> Unit, onVoice: (String) -> Unit,
    onTransition: (String, TaskStatus) -> Unit, onReschedule: (String) -> Unit,
    onReopen: (String) -> Unit, onComplete: (String, String) -> Unit,
    onRetryReminder: (String) -> Unit, onHistory: (TaskEntity) -> Unit, onDelete: (String) -> Unit,
    reportDrafts: Map<String, String>, onReportDraftChange: (String, String) -> Unit,
    draftState: TaskDraftUiState, onDraftTitle: (String) -> Unit, onDraftTime: (Long) -> Unit,
    onSaveDraft: () -> Unit, onRetryDraftLoad: () -> Unit, onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var tab by rememberSaveable { mutableStateOf("Upcoming") }
    val now by produceState(initialValue = System.currentTimeMillis()) {
        while (true) { delay(30_000); value = System.currentTimeMillis() }
    }
    val shown = when (tab) {
        "Upcoming" -> active?.let { TaskVisibility.upcoming(it, now) }
        "Overdue" -> active?.let { TaskVisibility.overdue(it, now) }
        else -> history
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    LaunchedEffect(speechText, speechTarget) {
        if (speechText.isNotBlank() && speechTarget == "plan") {
            val parsed = dev.cadence.app.domain.SpokenTaskParser.parse(speechText)
            onDraftTitle(parsed?.title ?: speechText)
            parsed?.scheduledTimeMillis?.let(onDraftTime)
            onSpeechTextConsumed()
        }
    }
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("A SIMPLE SYSTEM · FIVE PARTS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 14.dp))
                Text("THE DAILY RHYTHM.", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onSurface)
                Text("One connected loop turns intention into action, then gives you a calm moment to review.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf("PLAN", "PROMPT", "ACT", "REPORT", "REFLECT").forEachIndexed { index, label ->
                        val selected = index == 0
                        androidx.compose.material3.Surface(
                            modifier = Modifier.weight(1f),
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp)
                        ) {
                            Text(label, modifier = Modifier.padding(vertical = 7.dp), style = MaterialTheme.typography.labelSmall,
                                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
                        }
                    }
                }
                Card(shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("THE DAILY LOOP / 01", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Text("Plan one move", style = MaterialTheme.typography.titleLarge)
                        Text("Put one meaningful task on the day. Choose a time and keep the plan on your phone.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = draftState.draft.title,
                            onValueChange = onDraftTitle,
                            enabled = !draftState.loading && !draftState.saving,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = { Text("What needs your attention?") },
                            placeholder = { Text("A small, concrete action") }
                        )
                        Text("WHEN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(
                                onClick = { onDraftTime(System.currentTimeMillis() + 10 * 60_000L) },
                                enabled = !draftState.loading && !draftState.saving,
                                label = { Text("In 10 min") }
                            )
                            AssistChip(
                                onClick = { onDraftTime(System.currentTimeMillis() + 60 * 60_000L) },
                                enabled = !draftState.loading && !draftState.saving,
                                label = { Text("In 1 hour") }
                            )
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            AssistChip(
                                onClick = {
                                    val cal = Calendar.getInstance().apply {
                                        add(Calendar.DAY_OF_YEAR, 1)
                                        set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                                    }
                                    onDraftTime(cal.timeInMillis)
                                },
                                enabled = !draftState.loading && !draftState.saving,
                                label = { Text("Tomorrow 9 AM") }
                            )
                            OutlinedButton(enabled = !draftState.loading && !draftState.saving, onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = draftState.draft.scheduledTime }
                                DatePickerDialog(context, { _, year, month, day ->
                                    cal.set(year, month, day)
                                    TimePickerDialog(context, { _, hour, minute ->
                                        cal.set(Calendar.HOUR_OF_DAY, hour); cal.set(Calendar.MINUTE, minute)
                                        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                                        onDraftTime(cal.timeInMillis)
                                    }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), android.text.format.DateFormat.is24HourFormat(context)).show()
                                }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
                            }) { Text("Pick a time") }
                        }
                        Text("Scheduled · ${DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(draftState.draft.scheduledTime))}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        draftState.message?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
                        if (draftState.loading && draftState.message != null) TextButton(onClick = onRetryDraftLoad) { Text("Retry loading draft") }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Button(onClick = onSaveDraft, enabled = !draftState.loading && !draftState.saving && draftState.draft.title.isNotBlank()) { Text(if (draftState.saving) "Saving…" else "Add task") }
                            FilledTonalButton(onClick = { onVoice("plan") }, enabled = !draftState.loading && !draftState.saving) { Text("Dictate task") }
                        }
                        Text("Try: “Read 10 pages tomorrow at 6 pm.” Review the title and time before adding. Saved on this device.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                TextButton(onClick = onBack) { Text("← Today") }
                Text("Your moves", style = MaterialTheme.typography.headlineLarge)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Upcoming", "Overdue", "History").forEach { label ->
                        if (label == tab) Button(onClick = { tab = label }, modifier = Modifier.weight(1f)) { Text(label) }
                        else OutlinedButton(onClick = { tab = label }, modifier = Modifier.weight(1f)) { Text(label) }
                    }
                }
                Text(when (tab) {
                    "Upcoming" -> "Active tasks scheduled after now."
                    "Overdue" -> "Active tasks at or past their scheduled time. You can still act on them."
                    else -> "Completed and skipped tasks, including tasks reopened after a report. Open report history for each completion."
                }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (shown == null) item { Text("Loading tasks…", modifier = Modifier.padding(vertical = 16.dp)) }
        else if (shown.isEmpty()) item { Text("Nothing here yet.", modifier = Modifier.padding(vertical = 16.dp)) }
        items(shown.orEmpty(), key = { it.id }) { task ->
            TaskCard(task, onTransition, onReschedule, onReopen, speechText, speechTarget,
                onSpeechTextConsumed, onVoice, onComplete, onRetryReminder, onHistory, reportDrafts, onReportDraftChange, onDelete)
        }
        item { Text("Times are shown in your current time zone.", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(vertical = 16.dp)) }
    }
}

@Composable
fun ReportHistoryScreen(title: String, reports: List<TaskReport>?, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val formatter = DateTimeFormatter.ofPattern("d MMM yyyy, h:mm a")
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            TextButton(onClick = onBack) { Text("← Back") }
            Text("Report history", style = MaterialTheme.typography.headlineLarge)
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text("Newest first. Older migrated reports may show the task creation time rather than completion time.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (reports == null) item { Text("Loading reports…") }
        else if (reports.isEmpty()) item { Text("No saved reports for this task yet.") }
        items(reports.orEmpty(), key = { it.id }) { report ->
            Column(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(formatter.format(Instant.ofEpochMilli(report.createdAt).atZone(ZoneId.systemDefault())),
                    style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(report.reportText.ifEmpty { "(Empty report)" }, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}
