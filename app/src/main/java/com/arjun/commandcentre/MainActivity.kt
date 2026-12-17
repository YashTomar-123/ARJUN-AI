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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ArjunHome() }
    }
}

@Composable
private fun ArjunHome() {
    var command by remember { mutableStateOf("") }
    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Text("ARJUN", style = MaterialTheme.typography.headlineLarge)
                    Text("Personal AI Command Centre")
                    Text("Hybrid AI • Routine autonomy • Long-term memory",
                        style = MaterialTheme.typography.bodySmall)
                }
                item {
                    OutlinedTextField(
                        value = command, onValueChange = { command = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ask ARJUN") },
                        placeholder = { Text("Aaj ka study plan banao…") }
                    )
                    Button(onClick = { command = "" }, enabled = command.isNotBlank()) {
                        Text("Submit (core wiring pending)")
                    }
                }
                item { ModuleCard("Intelligence Core", "Online/offline routing and response policy") }
                item { ModuleCard("Long-term Memory", "Preferences, projects and learning history") }
                item { ModuleCard("Automation Engine", "Routine tasks run; sensitive actions need approval") }
                item { ModuleCard("Smart Browser", "Safe browsing and learning-focused recommendations") }
                item { ModuleCard("Video Manager", "Playback controls and content preferences") }
                item { ModuleCard("WhatsApp Manager", "Supported quick replies with confirmation safeguards") }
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
