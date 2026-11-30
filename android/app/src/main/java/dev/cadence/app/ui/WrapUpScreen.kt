package dev.cadence.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.cadence.app.data.DailyReflection
import dev.cadence.app.data.TaskEntity
import dev.cadence.app.domain.BriefingGenerator
import java.time.LocalDate

@Composable
fun WrapUpScreen(tasks: List<TaskEntity>, reflection: DailyReflection?, speechText: String,
                 speechTarget: String, onSpeechConsumed: () -> Unit, onVoice: (String) -> Unit,
                 onSave: (String) -> Unit, onBack: () -> Unit) {
    var text by rememberSaveable(reflection?.localDate ?: LocalDate.now().toString()) { mutableStateOf(reflection?.text.orEmpty()) }
    LaunchedEffect(reflection?.localDate, reflection?.text) { if (text.isEmpty()) text = reflection?.text.orEmpty() }
    LaunchedEffect(speechText, speechTarget) {
        if (speechText.isNotBlank() && speechTarget == "reflection") { text = speechText; onSpeechConsumed() }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("Close the loop.", style = MaterialTheme.typography.headlineLarge)
        Text(BriefingGenerator.evening(tasks), style = MaterialTheme.typography.bodyLarge)
        Text("A useful review", style = MaterialTheme.typography.titleLarge)
        Text("What moved forward? What got in the way? What is the smallest next step?", color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Today's reflection") })
        TextButton(onClick = { onVoice("reflection") }) { Text("Speak reflection") }
        Button(onClick = { onSave(text) }) { Text("Save reflection") }
        TextButton(onClick = onBack) { Text("Back to today") }
    }
}
