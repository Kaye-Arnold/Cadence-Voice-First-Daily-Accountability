package dev.cadence.app.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
    reportDrafts: Map<String, String>, onReportDraftChange: (String, String) -> Unit, onBack: () -> Unit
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
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onBack) { Text("← Today") }
                Text("Your tasks", style = MaterialTheme.typography.headlineLarge)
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
