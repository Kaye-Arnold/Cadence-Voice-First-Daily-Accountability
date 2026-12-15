package dev.cadence.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.cadence.app.data.DailyReflection
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.data.TaskStatus
import dev.cadence.app.domain.BriefingGenerator
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun WrapUpScreen(
    tasks: List<TaskEntity>,
    reflection: DailyReflection?,
    history: List<TaskEntity>,
    speechText: String,
    speechTarget: String,
    onSpeechConsumed: () -> Unit,
    onVoice: (String) -> Unit,
    onSave: (String) -> Unit,
    onBack: () -> Unit
) {
    var text by rememberSaveable(reflection?.localDate ?: LocalDate.now().toString()) { mutableStateOf(reflection?.text.orEmpty()) }
    LaunchedEffect(reflection?.localDate, reflection?.text) { if (text.isEmpty()) text = reflection?.text.orEmpty() }
    LaunchedEffect(speechText, speechTarget) {
        if (speechText.isNotBlank() && speechTarget == "reflection") { text = speechText; onSpeechConsumed() }
    }
    val completedToday = tasks.count { it.status == TaskStatus.COMPLETED }
    val completedAllTime = history.count { it.status == TaskStatus.COMPLETED }
    val recent = history.sortedByDescending { it.createdAt }.take(5)
    val dateFormat = DateTimeFormatter.ofPattern("EEE · h:mm a")

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("04 REPORT · 05 REFLECT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Text("CALM REVIEW.", style = MaterialTheme.typography.headlineLarge)
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("THE CADENCE PRINCIPLE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                Text("Consistency is built by returning, not by never falling behind.", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            MetricCard("TODAY", "$completedToday / ${tasks.size}", "moves completed", Modifier.weight(1f))
            MetricCard("ALL TIME", "$completedAllTime", "completed moves · on device", Modifier.weight(1f))
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("RECENT CHECK-INS", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (recent.isEmpty()) {
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(16.dp)) {
                    Text("Your check-ins will appear here. Every return counts.", Modifier.fillMaxWidth().padding(16.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                    Column {
                        recent.forEachIndexed { index, task ->
                            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(task.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    val status = when (task.status) {
                                        TaskStatus.COMPLETED -> "Completed"
                                        TaskStatus.SKIPPED -> "Skipped calmly"
                                        else -> "Still open"
                                    }
                                    Text("${dateFormat.format(Instant.ofEpochMilli(task.createdAt).atZone(ZoneId.systemDefault()))} · $status", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(when (task.status) {
                                    TaskStatus.COMPLETED -> "✓"
                                    TaskStatus.SKIPPED -> "–"
                                    else -> "↻"
                                }, style = MaterialTheme.typography.titleLarge, color = if (task.status == TaskStatus.COMPLETED) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (index < recent.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
            }
        }
        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.inverseSurface)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("PRIVATE BY DESIGN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primaryContainer)
                Text("YOUR DAY. YOUR PHONE.", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.inverseOnSurface)
                Text("Your plans and reflections stay right here on your phone—no sign-ups, no cloud tracking, and no noise.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primaryContainer)
                Text("NO ACCOUNT NEEDED   ·   WORKS OFFLINE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.inverseOnSurface)
            }
        }
        Text("TONIGHT'S REFLECTION", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text(BriefingGenerator.evening(tasks), style = MaterialTheme.typography.bodyLarge)
        OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth(), label = { Text("What would you like to remember?") }, minLines = 3)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onVoice("reflection") }) { Text("Speak reflection") }
            Button(onClick = { onSave(text) }) { Text("Save reflection") }
        }
        TextButton(onClick = onBack) { Text("Back to today") }
    }
}

@Composable
private fun MetricCard(eyebrow: String, figure: String, description: String, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(eyebrow, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(figure, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
