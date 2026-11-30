package com.cadence.accountability

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.cadence.accountability.alarm.AlarmScheduler
import com.cadence.accountability.data.*
import com.cadence.accountability.voice.VoiceEngine
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CadenceTheme { CadenceScreen() } }
    }
}

@Composable
private fun CadenceTheme(content: @Composable () -> Unit) {
    val dark = androidx.compose.foundation.isSystemInDarkTheme()
    val scheme = if (dark) darkColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFFA4D5BA), onPrimary = androidx.compose.ui.graphics.Color(0xFF073825),
        surface = androidx.compose.ui.graphics.Color(0xFF101510), surfaceContainer = androidx.compose.ui.graphics.Color(0xFF1C211C)
    ) else lightColorScheme(
        primary = androidx.compose.ui.graphics.Color(0xFF205F45), onPrimary = androidx.compose.ui.graphics.Color.White,
        primaryContainer = androidx.compose.ui.graphics.Color(0xFFBFEFD2), surface = androidx.compose.ui.graphics.Color(0xFFF7FAF3),
        surfaceContainer = androidx.compose.ui.graphics.Color(0xFFE9EFE7)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

private fun pickDateTime(context: android.content.Context, initial: Long, onPicked: (Long) -> Unit) {
    val cal = Calendar.getInstance().apply { timeInMillis = initial }
    DatePickerDialog(context, { _, year, month, day ->
        cal.set(year, month, day)
        TimePickerDialog(context, { _, hour, minute ->
            cal.set(Calendar.HOUR_OF_DAY, hour); cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            onPicked(cal.timeInMillis)
        }, cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE), true).show()
    }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
}

private fun date(value: Long): String = DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(value))

@Composable
private fun CadenceScreen() {
    val context = LocalContext.current
    val db = remember { CadenceDatabase.getInstance(context) }
    val repo = remember { TaskRepository(db) }
    val tasks by repo.observeAll().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var title by remember { mutableStateOf("") }
    var due by remember { mutableLongStateOf(System.currentTimeMillis() + 60 * 60 * 1000) }
    var message by remember { mutableStateOf("") }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) message = "Notifications are off. Enable them in app settings to receive prompts."
    }
    val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) message = "Microphone unavailable. You can always type your report."
    }
    fun run(action: suspend () -> Unit) {
        scope.launch { try { action() } catch (e: Exception) { message = e.message ?: "Something went wrong." } }
    }
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text("CADENCE", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, letterSpacing = 3.sp)
            Spacer(Modifier.height(12.dp))
            Text("Make room for\nwhat matters.", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Text("Plan → Prompt → Act → Report → Reflect", style = MaterialTheme.typography.bodyMedium)
        }
        item {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Make prompts reliable", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("On TECNO / HiOS, allow notifications and alarms. Exempt Cadence from battery optimization, and allow auto-start in Phone Master if available. Settings vary by device.")
                    if (Build.VERSION.SDK_INT >= 33) OutlinedButton(onClick = { notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS) }) { Text("Allow notifications") }
                    OutlinedButton(onClick = {
                        try { AlarmScheduler.exactAlarmPermissionIntent(context)?.let { context.startActivity(it) } }
                        catch (_: Exception) { message = "Open system settings to allow alarms and reminders." }
                    }) { Text(if (AlarmScheduler.canScheduleExactAlarms(context)) "Exact alarms enabled" else "Allow exact alarms") }
                    OutlinedButton(onClick = {
                        try { context.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)) }
                        catch (_: Exception) { message = "Open battery settings and exempt Cadence." }
                    }) { Text("Open battery settings") }
                    Text("Without exact alarm access, prompts may arrive late. Battery and manufacturer settings can still delay alarms.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        item {
            Card { Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("01 / PLAN", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text("What's your next step?", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("A small, clear action") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { pickDateTime(context, due) { due = it } }) { Text("Prompt: ${date(due)}") }
                Button(onClick = {
                    if (title.isBlank() || due <= System.currentTimeMillis()) { message = "Enter a task and choose a future time." }
                    else { val taskTitle = title; val time = due; title = ""; run {
                        val id = repo.addTask(taskTitle, time)
                        AlarmScheduler.schedule(context, db.taskDao().getById(id)!!)
                        message = "Your prompt is set."
                    } }
                }, modifier = Modifier.fillMaxWidth()) { Text("Add to my day") }
            } }
        }
        if (message.isNotBlank()) item { Text(message, color = MaterialTheme.colorScheme.primary) }
        item { Text("YOUR DAY  /  ${tasks.size}", style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp) }
        if (tasks.isEmpty()) item { Text("Nothing planned yet. Start with one thing.", style = MaterialTheme.typography.bodyLarge) }
        items(tasks, key = { it.id }) { task ->
            TaskCard(task, onTransition = { status, report -> run {
                val updated = repo.transition(task.id, status, report)
                AlarmScheduler.cancel(context, task.id)
                if (status == TaskStatus.SNOOZED || status == TaskStatus.PENDING) AlarmScheduler.schedule(context, updated)
            } }, onReschedule = { time -> run { val updated = repo.reschedule(task.id, time); AlarmScheduler.schedule(context, updated) } },
                onReflect = { text -> run { repo.saveReflection(task.id, text); message = "Reflection saved on this device." } },
                onDelete = { run { AlarmScheduler.cancel(context, task.id); repo.delete(task.id) } },
                onMicPermission = { micPermission.launch(Manifest.permission.RECORD_AUDIO) })
        }
        item { Spacer(Modifier.height(30.dp)); Text("PRIVATE BY DESIGN · STORED ON YOUR DEVICE", style = MaterialTheme.typography.labelSmall) }
    }
}

@Composable
private fun TaskCard(task: TaskEntity, onTransition: (TaskStatus, String?) -> Unit,
                     onReschedule: (Long) -> Unit, onReflect: (String) -> Unit,
                     onDelete: () -> Unit, onMicPermission: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var report by remember(task.id) { mutableStateOf(task.reportText ?: "") }
    var reflection by remember(task.id) { mutableStateOf(task.reflectionText ?: "") }
    var listening by remember { mutableStateOf(false) }
    var voiceHint by remember { mutableStateOf("") }
    Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer)) {
        Column(Modifier.fillMaxWidth().padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(task.status.name.replace('_', ' '), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text(task.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(date(task.dueAtMillis), style = MaterialTheme.typography.bodyMedium)
            when (task.status) {
                TaskStatus.PENDING -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onTransition(TaskStatus.IN_PROGRESS, null) }) { Text("Start") }
                        OutlinedButton(onClick = { onTransition(TaskStatus.SKIPPED, null) }) { Text("Skip") }
                    }
                    TextButton(onClick = { pickDateTime(context, task.dueAtMillis) { if (it > System.currentTimeMillis()) onReschedule(it) } }) { Text("Reschedule") }
                }
                TaskStatus.IN_PROGRESS -> {
                    OutlinedTextField(report, { report = it }, label = { Text("How did it go? Type or speak") }, modifier = Modifier.fillMaxWidth())
                    TextButton(enabled = !listening, onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
                            onMicPermission(); voiceHint = "Grant microphone access, then tap Speak again. You can also type."
                        } else scope.launch {
                            listening = true; voiceHint = "Listening for up to 4 seconds…"
                            val result = VoiceEngine.recognize(context)
                            if (result != null) { report = result; voiceHint = "Transcript ready to edit." }
                            else voiceHint = "Voice unavailable or timed out. Please type your report."
                            listening = false
                        }
                    }) { Text(if (listening) "Listening…" else "Speak report") }
                    if (voiceHint.isNotEmpty()) Text(voiceHint, style = MaterialTheme.typography.bodySmall)
                    Button(onClick = { onTransition(TaskStatus.COMPLETED, report) }) { Text("Complete & save report") }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onTransition(TaskStatus.SNOOZED, null) }) { Text("Snooze 10m") }
                        OutlinedButton(onClick = { onTransition(TaskStatus.SKIPPED, null) }) { Text("Skip") }
                    }
                }
                TaskStatus.COMPLETED, TaskStatus.SKIPPED -> {
                    if (!task.reportText.isNullOrBlank()) Text("Report: ${task.reportText}")
                    OutlinedTextField(reflection, { reflection = it }, label = { Text("Reflect: what did you learn?") }, modifier = Modifier.fillMaxWidth())
                    TextButton(onClick = { onReflect(reflection) }) { Text("Save reflection") }
                    OutlinedButton(onClick = { onTransition(TaskStatus.PENDING, null) }) { Text("Roll over to tomorrow") }
                }
                TaskStatus.SNOOZED, TaskStatus.RESCHEDULED -> Text("Prompt scheduled. To plan a new action, add a task.", style = MaterialTheme.typography.bodySmall)
            }
            TextButton(onClick = onDelete) { Text("Delete task") }
        }
    }
}
