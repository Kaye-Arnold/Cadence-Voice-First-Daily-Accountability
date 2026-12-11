package dev.cadence.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import android.content.Intent
import android.provider.Settings
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberCoroutineScope
import dev.cadence.app.data.TaskReport
import dev.cadence.app.service.SpeechService
import dev.cadence.app.service.DeviceSettingsHelper
import dev.cadence.app.ui.DashboardScreen
import dev.cadence.app.ui.MainViewModel
import dev.cadence.app.ui.OnboardingScreen
import dev.cadence.app.ui.WrapUpScreen
import dev.cadence.app.ui.TaskBrowserScreen
import dev.cadence.app.ui.ReportHistoryScreen
import dev.cadence.app.ui.theme.CadenceTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CadenceTheme {
                val tasks by viewModel.tasks.collectAsStateWithLifecycle()
                val reflection by viewModel.reflection.collectAsStateWithLifecycle()
                val error by viewModel.error.collectAsStateWithLifecycle()
                var page by rememberSaveable { mutableStateOf("dashboard") }
                var historyTaskId by rememberSaveable { mutableStateOf("") }
                var historyTaskTitle by rememberSaveable { mutableStateOf("") }
                var historyReturnPage by rememberSaveable { mutableStateOf("dashboard") }
                val stateHolder = rememberSaveableStateHolder()
                val draftState by viewModel.taskDraft.state.collectAsStateWithLifecycle()
                // Shared across Today and browser cards so navigation cannot discard an open report editor.
                var reportDrafts by rememberSaveable { mutableStateOf(hashMapOf<String, String>()) }
                val updateReport: (String, String) -> Unit = { id, text ->
                    reportDrafts = HashMap(reportDrafts).apply { put(id, text) }
                }
                val deleteTask: (String) -> Unit = { id ->
                    viewModel.deleteTask(id) {
                        reportDrafts = HashMap(reportDrafts).apply { remove(id) }
                    }
                }
                var speechText by remember { mutableStateOf("") }
                var speechTarget by remember { mutableStateOf("plan") }
                var spokenEnabled by remember { mutableStateOf(viewModel.spokenRemindersEnabled) }
                val scope = rememberCoroutineScope()
                val speechService = remember { SpeechService(applicationContext) }

                val runSpeech: () -> Unit = {
                    scope.launch {
                        speechText = try { speechService.listenForCommand().orEmpty() } catch (e: kotlinx.coroutines.CancellationException) { throw e } catch (_: Exception) { "" }
                        if (speechText.isBlank()) viewModel.error.value = "Voice unavailable or timed out. Please type instead."
                    }
                }
                val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted) runSpeech()
                }
                val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }

                fun askForNotifications() {
                    if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(
                            this@MainActivity, Manifest.permission.POST_NOTIFICATIONS
                        ) != android.content.pm.PackageManager.PERMISSION_GRANTED
                    ) notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    else if (Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        runCatching { startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, packageName)) }
                    }
                }


                Surface(color = MaterialTheme.colorScheme.surface) {
                    Scaffold { insets ->
                        Column(Modifier.padding(insets)) {
                        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
                        stateHolder.SaveableStateProvider(page) {
                        when (page) {
                            "setup" -> OnboardingScreen(
                                onNotifications = ::askForNotifications,
                                onExactAlarms = { DeviceSettingsHelper.openExactAlarmSettings(this@MainActivity) },
                                onBatterySettings = { DeviceSettingsHelper.openBatteryOptimizationSettings(this@MainActivity) },
                                onDndSettings = { DeviceSettingsHelper.openDoNotDisturbAccessSettings(this@MainActivity) },
                                spokenRemindersEnabled = spokenEnabled,
                                onSpokenRemindersChanged = {
                                    spokenEnabled = it
                                    viewModel.setSpokenRemindersEnabled(it)
                                },
                                onBack = { page = "dashboard" }
                            )
                            "wrap" -> WrapUpScreen(tasks = tasks, reflection = reflection, speechText = speechText,
                                speechTarget = speechTarget, onSpeechConsumed = { speechText = "" },
                                onVoice = { target ->
                                    speechTarget = target
                                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) runSpeech()
                                    else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                }, onSave = { viewModel.saveReflection(it) }, onBack = { page = "dashboard" })
                            "browse" -> {
                                val active by viewModel.activeTasks.collectAsStateWithLifecycle()
                                val history by viewModel.historyTasks.collectAsStateWithLifecycle()
                                TaskBrowserScreen(active, history, speechText, speechTarget,
                                    onSpeechTextConsumed = { speechText = "" },
                                    onVoice = { target ->
                                        speechTarget = target
                                        if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) runSpeech()
                                        else micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    },
                                    onTransition = { id, status -> viewModel.transition(id, status) },
                                    onReschedule = { viewModel.rescheduleOneHour(it) },
                                    onReopen = { viewModel.reopenTomorrow(it) },
                                    onComplete = { id, text -> viewModel.completeWithReport(id, text) },
                                    onRetryReminder = { viewModel.retryReminder(it) },
                                    onHistory = { task -> historyTaskId = task.id; historyTaskTitle = task.title; historyReturnPage = page; page = "reports" },
                                    reportDrafts = reportDrafts, onReportDraftChange = updateReport,
                                    onDelete = deleteTask, onBack = { page = "dashboard" })
                            }
                            "reports" -> {
                                val reportFlow = remember(historyTaskId) { viewModel.reportsFor(historyTaskId) }
                                val reports by reportFlow.collectAsStateWithLifecycle(initialValue = null as List<TaskReport>?)
                                ReportHistoryScreen(historyTaskTitle, reports, onBack = { page = historyReturnPage })
                            }
                            else -> DashboardScreen(
                                tasks = tasks,
                                speechText = speechText,
                                onSpeechTextConsumed = { speechText = "" },
                                speechTarget = speechTarget,
                                onVoice = { target ->
                                    speechTarget = target
                                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                        runSpeech()
                                    } else {
                                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                draftState = draftState,
                                onDraftTitle = viewModel.taskDraft::updateTitle,
                                onDraftTime = viewModel.taskDraft::updateTime,
                                onSaveDraft = viewModel.taskDraft::submit,
                                onRetryDraftLoad = viewModel.taskDraft::retryLoad,
                                onBrowse = { page = "browse" },
                                onHistory = { task -> historyTaskId = task.id; historyTaskTitle = task.title; historyReturnPage = page; page = "reports" },
                                reportDrafts = reportDrafts,
                                onReportDraftChange = updateReport,
                                onComplete = { id, text -> viewModel.completeWithReport(id, text) },
                                onRetryReminder = { id -> viewModel.retryReminder(id) },
                                onDelete = deleteTask,
                                onTransition = { id, status -> viewModel.transition(id, status) },
                                onReschedule = { id -> viewModel.rescheduleOneHour(id) },
                                onRescheduleTenMinutes = { id -> viewModel.rescheduleTenMinutes(id) },
                                onReopen = { id -> viewModel.reopenTomorrow(id) },
                                onSetup = { page = "setup" },
                                onWrapUp = { page = "wrap" }
                            )
                        }
                        }
                        }
                    }
                }
            }
        }
    }
}
