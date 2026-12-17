package com.arjun.commandcentre

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.arjun.commandcentre.core.AssistantMode
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ArjunApplication).container
        setContent {
            ArjunHome(
                modeFlow = container.modePreferences.mode,
                onModeSelected = { mode ->
                    lifecycleScope.launch { container.modePreferences.setMode(mode) }
                }
            )
        }
    }
}

@Composable
private fun ArjunHome(
    modeFlow: kotlinx.coroutines.flow.Flow<AssistantMode>,
    onModeSelected: (AssistantMode) -> Unit
) {
    var command by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf("Command engine setup is in progress.") }
    val mode by modeFlow.collectAsState(initial = AssistantMode.MANUAL)

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("ARJUN", style = MaterialTheme.typography.headlineLarge)
                    Text("Personal AI Command Centre")
                    Text("Your assistant. Your permissions. Your choice.",
                        style = MaterialTheme.typography.bodySmall)
                }
                item {
                    Text("AI operating mode", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistantMode.entries.forEach { option ->
                            FilterChip(
                                selected = mode == option,
                                onClick = { onModeSelected(option) },
                                label = { Text(option.name) }
                            )
                        }
                    }
                    Text(
                        when (mode) {
                            AssistantMode.ONLINE -> "Online mode selected. Cloud provider setup is still pending."
                            AssistantMode.OFFLINE -> "Offline mode selected. On-device model setup is still pending."
                            AssistantMode.MANUAL -> "Manual mode selected. You choose the operating mode."
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                item {
                    OutlinedTextField(
                        value = command,
                        onValueChange = { command = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ask ARJUN") },
                        placeholder = { Text("Aaj ke exam ke liye notes banao…") }
                    )
                    Button(
                        onClick = {
                            feedback = "Request received. AI provider and action tools are not connected yet; no external action was performed."
                            command = ""
                        },
                        enabled = command.isNotBlank()
                    ) { Text("Send command") }
                    Text(feedback, style = MaterialTheme.typography.bodySmall)
                }
                item { ModuleCard("Intelligence Core", "Online / Offline / Manual mode selection") }
                item { ModuleCard("Long-term Memory", "Local Room database foundation; user-controlled memory") }
                item { ModuleCard("Automation Engine", "Routine tasks; sensitive actions require approval") }
                item { ModuleCard("Smart Browser", "Strict safe-browsing controls — integration pending") }
                item { ModuleCard("Video Manager", "Playback controls — integration pending") }
                item { ModuleCard("Research & Exam Agent", "PYQ, syllabus, research and notes workflow — integration pending") }
                item { ModuleCard("WhatsApp Manager", "Supported quick replies — integration pending") }
                item { ModuleCard("Phone Control", "Permission-based camera and device actions — integration pending") }
            }
        }
    }
}

@Composable
private fun ModuleCard(title: String, description: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
