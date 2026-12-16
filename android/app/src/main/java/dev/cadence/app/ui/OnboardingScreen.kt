package dev.cadence.app.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun OnboardingScreen(
    onNotifications: () -> Unit,
    onExactAlarms: () -> Unit,
    onBatterySettings: () -> Unit,
    onDndSettings: () -> Unit,
    onVoiceTest: () -> Unit,
    spokenRemindersEnabled: Boolean,
    themeMode: String,
    onThemeModeChanged: (String) -> Unit,
    onSpokenRemindersChanged: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("REMINDERS & VOICE", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        Text("PHONE SETUP.", style = MaterialTheme.typography.headlineLarge)
        Text("A few optional settings help Cadence remind you on time. Your plans stay on this phone.", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Appearance", style = MaterialTheme.typography.titleLarge)
                Text("Choose a quiet palette, or follow your device setting.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    listOf("system" to "System", "light" to "Light", "dark" to "Dark").forEach { (value, label) ->
                        if (themeMode == value) Button(onClick = { onThemeModeChanged(value) }, modifier = Modifier.weight(1f)) {
                            Text(label, maxLines = 1)
                        } else OutlinedButton(onClick = { onThemeModeChanged(value) }, modifier = Modifier.weight(1f)) {
                            Text(label, maxLines = 1)
                        }
                    }
                }
            }
        }

        SetupCard("Notifications", "Allow Cadence notifications. Without this, silent fallback prompts cannot appear.", "Allow notifications", onNotifications)
        SetupCard("On-time reminders", "Grant exact-alarm access for the closest available timing. If denied, Cadence uses an inexact idle-compatible alarm; delivery may be delayed.", "Open alarm access", onExactAlarms)
        SetupCard("Battery & HiOS", "On TECNO/HiOS, review battery optimization, Auto-start and DuraSpeed/background restrictions. Labels vary by HiOS build; do not force-stop Cadence.", "Battery settings", onBatterySettings)
        SetupCard("Do Not Disturb (optional)", "Allow Notification Policy Access so Cadence can read whether DND is active. Cadence never changes your DND policy. Without this access, spoken reminders stay off. A notification is always attempted first.", "Open DND access", onDndSettings)
        SetupCard("Voice input", "Dictate a task or note using Android's on-device speech model. Try the recognizer here; nothing is saved by this test.", "Test voice input", onVoiceTest)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Spoken reminders", style = MaterialTheme.typography.titleMedium)
                Text("Turn this off to use notifications only.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = spokenRemindersEnabled, onCheckedChange = onSpokenRemindersChanged)
        }
        Text("Voice is push-to-talk, not always listening. Dictation stays on-device and needs a supported offline language model plus microphone permission. Review every interpreted title and time before saving; typing is always available.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        TextButton(onClick = onBack) { Text("Back to today") }
    }
}

@Composable
private fun SetupCard(title: String, body: String, action: String, onClick: () -> Unit) {
    Card(shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            OutlinedButton(onClick = onClick) { Text(action) }
        }
    }
}
