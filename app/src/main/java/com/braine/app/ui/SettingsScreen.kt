package com.braine.app.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.braine.app.data.Settings
import com.braine.app.ui.theme.BrainColors

@Composable
fun SettingsScreen(
    settings: Settings,
    versionName: String,
    onChange: ((Settings) -> Settings) -> Unit,
    onReminderToggle: (Boolean) -> Unit,
    onReset: () -> Unit,
) {
    var confirmReset by remember { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium)
        SectionTitle("Training")
        Panel(Modifier.fillMaxWidth()) {
            Text("Daily goal: ${settings.dailyGoal} games", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = settings.dailyGoal.toFloat(),
                onValueChange = { v -> onChange { it.copy(dailyGoal = v.toInt()) } },
                valueRange = 1f..8f,
                steps = 6,
            )
            HorizontalDivider(color = BrainColors.Outline)
            ToggleRow("Vibration feedback", "Buzz on right and wrong answers", settings.haptics) { v ->
                onChange { it.copy(haptics = v) }
            }
        }
        SectionTitle("Reminder")
        Panel(Modifier.fillMaxWidth()) {
            ToggleRow(
                "Daily reminder",
                "A nudge if you haven't trained yet that day",
                settings.reminderEnabled,
                onReminderToggle,
            )
            if (settings.reminderEnabled) {
                Spacer(Modifier.height(8.dp))
                Text("Remind me at ${formatHour(settings.reminderHour)}", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = settings.reminderHour.toFloat(),
                    onValueChange = { v -> onChange { it.copy(reminderHour = v.toInt()) } },
                    valueRange = 6f..23f,
                    steps = 16,
                )
            }
        }
        SectionTitle("Data")
        Panel(Modifier.fillMaxWidth()) {
            Text(
                "All progress is stored only on this device.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = { confirmReset = true }) {
                Text("Reset all progress", color = BrainColors.Red)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Braine v$versionName",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally),
        )
    }

    if (confirmReset) {
        AlertDialog(
            onDismissRequest = { confirmReset = false },
            title = { Text("Reset all progress?") },
            text = { Text("This permanently deletes your scores, levels and streak.") },
            confirmButton = {
                TextButton(onClick = { confirmReset = false; onReset() }) { Text("Reset", color = BrainColors.Red) }
            },
            dismissButton = { TextButton(onClick = { confirmReset = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun ToggleRow(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun formatHour(h: Int): String = when {
    h == 0 -> "12 AM"
    h < 12 -> "$h AM"
    h == 12 -> "12 PM"
    else -> "${h - 12} PM"
}
