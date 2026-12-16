package dev.cadence.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import android.content.Intent
import android.provider.Settings
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.rememberCoroutineScope
import dev.cadence.app.data.TaskReport
import dev.cadence.app.service.SpeechIssue
import dev.cadence.app.service.SpeechResult
import dev.cadence.app.service.SpeechService
import dev.cadence.app.service.DeviceSettingsHelper
import dev.cadence.app.ui.CadenceBottomNavigation
import dev.cadence.app.ui.CadenceSplash
import dev.cadence.app.ui.CadenceTopBar
import dev.cadence.app.ui.VoiceFeedbackPanel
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
            var themeMode by rememberSaveable {
                mutableStateOf(getSharedPreferences("cadence_settings", MODE_PRIVATE).getString("theme_mode", "system") ?: "system")
            }
            CadenceTheme(mode = themeMode) {
                val darkBars = when (themeMode) {
                    "dark" -> true
                    "light" -> false
                    else -> isSystemInDarkTheme()
                }
                SideEffect {
                    window.statusBarColor = if (darkBars) android.graphics.Color.rgb(18, 19, 23) else android.graphics.Color.rgb(245, 246, 252)
                    window.navigationBarColor = if (darkBars) android.graphics.Color.rgb(18, 19, 23) else android.graphics.Color.rgb(245, 246, 252)
                    WindowInsetsControllerCompat(window, window.decorView).apply {
                        isAppearanceLightStatusBars = !darkBars
                        isAppearanceLightNavigationBars = !darkBars
                    }
                }
                var showSplash by remember { mutableStateOf(true) }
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
                var voiceMessage by rememberSaveable { mutableStateOf<String?>(null) }
                var isListening by remember { mutableStateOf(false) }
                var spokenEnabled by remember { mutableStateOf(viewModel.spokenRemindersEnabled) }
                val scope = rememberCoroutineScope()
                val speechService = remember { SpeechService(applicationContext) }

                val runSpeech: () -> Unit = {
                    if (!isListening) scope.launch {
                        isListening = true
                        voiceMessage = "Listening. Say a task and when, or dictate a note."
                        try {
                            when (val result = speechService.listenForCommand()) {
                                is SpeechResult.Recognized -> {
                                    if (speechTarget == "voice-test") {
                                        voiceMessage = "Heard “${result.text}”. On-device speech responded; nothing was saved."
                                    } else {
                                        speechText = result.text
                                        voiceMessage = "Captured on this phone. Review the text before saving."
                                    }
                                }
                                is SpeechResult.Failed -> {
                                    voiceMessage = when (result.issue) {
                                        SpeechIssue.UNAVAILABLE -> "On-device speech is unavailable. Check Android's speech service and offline language model, or type instead."
                                        SpeechIssue.NO_MATCH -> "I didn't catch any words. Tap Speak to try again, or type instead."
                                        SpeechIssue.TIMED_OUT -> "Listening timed out. Tap Speak to try again, or type instead."
                                        SpeechIssue.PERMISSION_DENIED -> "Microphone permission is off. Allow it in Android Settings, or type instead."
                                        SpeechIssue.LANGUAGE_UNAVAILABLE -> "An offline speech model for this language isn't available. Install one in Android speech settings, or type instead."
                                        SpeechIssue.SERVICE_ERROR -> "The on-device speech service stopped. Try again, or type instead."
                                    }
                                }
                            }
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            voiceMessage = "The on-device speech service stopped. Try again, or type instead."
                        } finally {
                            isListening = false
                        }
                    }
                }
                val micPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                    if (granted) runSpeech()
                    else voiceMessage = "Microphone permission is off. Allow it in Android Settings, or type instead."
                }
                fun requestVoice(target: String) {
                    speechTarget = target
                    speechText = ""
                    voiceMessage = null
                    if (ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.RECORD_AUDIO) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                        runSpeech()
                    } else {
                        micPermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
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


                if (showSplash) {
                    CadenceSplash(onFinished = { showSplash = false })
                } else {
                    Scaffold(
                        topBar = { CadenceTopBar() },
                        bottomBar = {
                            if (page in setOf("dashboard", "browse", "wrap", "setup")) {
                                CadenceBottomNavigation(page) { destination -> page = destination }
                            }
                        }
                    ) { insets ->
                        Column(Modifier.padding(insets)) {
                        VoiceFeedbackPanel(
                            message = voiceMessage,
                            listening = isListening,
                            onDismiss = { voiceMessage = null },
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                        if (error != null) Text(error!!, color = MaterialTheme.colorScheme.error)
                        stateHolder.SaveableStateProvider(page) {
                        when (page) {
                            "setup" -> OnboardingScreen(
                                onNotifications = ::askForNotifications,
                                onExactAlarms = { DeviceSettingsHelper.openExactAlarmSettings(this@MainActivity) },
                                onBatterySettings = { DeviceSettingsHelper.openBatteryOptimizationSettings(this@MainActivity) },
                                onDndSettings = { DeviceSettingsHelper.openDoNotDisturbAccessSettings(this@MainActivity) },
                                onVoiceTest = { requestVoice("voice-test") },
                                spokenRemindersEnabled = spokenEnabled,
                                themeMode = themeMode,
                                onThemeModeChanged = { mode ->
                                    themeMode = mode
                                    getSharedPreferences("cadence_settings", MODE_PRIVATE).edit().putString("theme_mode", mode).apply()
                                },
                                onSpokenRemindersChanged = {
                                    spokenEnabled = it
                                    viewModel.setSpokenRemindersEnabled(it)
                                },
                                onBack = { page = "dashboard" }
                            )
                            "wrap" -> {
                                val history by viewModel.historyTasks.collectAsStateWithLifecycle()
                                WrapUpScreen(tasks = tasks, reflection = reflection, history = history.orEmpty(), speechText = speechText,
                                speechTarget = speechTarget, onSpeechConsumed = { speechText = "" },
                                onVoice = ::requestVoice,
                                onSave = { viewModel.saveReflection(it) }, onBack = { page = "dashboard" })
                            }
                            "browse" -> {
                                val active by viewModel.activeTasks.collectAsStateWithLifecycle()
                                val history by viewModel.historyTasks.collectAsStateWithLifecycle()
                                TaskBrowserScreen(active, history, speechText, speechTarget,
                                    onSpeechTextConsumed = { speechText = "" },
                                    onVoice = ::requestVoice,
                                    onTransition = { id, status -> viewModel.transition(id, status) },
                                    onReschedule = { viewModel.rescheduleOneHour(it) },
                                    onReopen = { viewModel.reopenTomorrow(it) },
                                    onComplete = { id, text -> viewModel.completeWithReport(id, text) },
                                    onRetryReminder = { viewModel.retryReminder(it) },
                                    onHistory = { task -> historyTaskId = task.id; historyTaskTitle = task.title; historyReturnPage = page; page = "reports" },
                                    reportDrafts = reportDrafts, onReportDraftChange = updateReport,
                                    draftState = draftState,
                                    onDraftTitle = viewModel.taskDraft::updateTitle,
                                    onDraftTime = viewModel.taskDraft::updateTime,
                                    onSaveDraft = viewModel.taskDraft::submit,
                                    onRetryDraftLoad = viewModel.taskDraft::retryLoad,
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
                                onVoice = ::requestVoice,
                                onDraftTitle = viewModel.taskDraft::updateTitle,
                                onDraftTime = viewModel.taskDraft::updateTime,
                                onVoiceParsed = { parsed ->
                                    voiceMessage = when {
                                        parsed == null -> "I heard the words, but couldn't identify a task. Edit the title and choose a time before adding."
                                        parsed.scheduleWarning != null -> "Draft title filled. ${parsed.scheduleWarning}"
                                        parsed.scheduledTimeMillis != null -> "Task title and time filled from your words. Review the draft, then tap Add task to confirm."
                                        else -> "Task title filled. Choose when to do it, review the draft, then tap Add task to confirm."
                                    }
                                },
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
