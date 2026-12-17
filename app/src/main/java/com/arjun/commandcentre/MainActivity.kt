package com.arjun.commandcentre

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.arjun.commandcentre.ai.SecureAiSettings
import com.arjun.commandcentre.core.ArjunSystemPrompt
import com.arjun.commandcentre.core.AssistantMode
import kotlinx.coroutines.launch

private data class ChatLine(val role: String, val text: String)

class MainActivity : ComponentActivity() {
    private lateinit var ai: SecureAiSettings

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as ArjunApplication).container
        ai = SecureAiSettings(applicationContext)
        setContent {
            ArjunHome(
                modeFlow = container.modePreferences.mode,
                ai = ai,
                onModeSelected = { mode -> lifecycleScope.launch { container.modePreferences.setMode(mode) } },
                onAsk = { history, done ->
                    lifecycleScope.launch {
                        val answer = runCatching {
                            ai.ask(ArjunSystemPrompt.BASE, history.map { it.role to it.text })
                        }.getOrElse { "ARJUN: ${it.message ?: "Request failed"}" }
                        done(answer)
                    }
                },
                onOpenCamera = {
                    runCatching { startActivity(Intent(MediaStore.ACTION_IMAGE_CAPTURE)) }
                        .onFailure { }
                },
                onOpenWeb = { address ->
                    val safe = address.trim().let { if (it.startsWith("https://") || it.startsWith("http://")) it else "https://$it" }
                    runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(safe))) }
                }
            )
        }
    }
}

@Composable
private fun ArjunHome(
    modeFlow: kotlinx.coroutines.flow.Flow<AssistantMode>,
    ai: SecureAiSettings,
    onModeSelected: (AssistantMode) -> Unit,
    onAsk: (List<ChatLine>, (String) -> Unit) -> Unit,
    onOpenCamera: () -> Unit,
    onOpenWeb: (String) -> Unit
) {
    var prompt by remember { mutableStateOf("") }
    var apiKey by remember { mutableStateOf("") }
    var baseUrl by remember { mutableStateOf(ai.baseUrl()) }
    var model by remember { mutableStateOf(ai.model()) }
    var website by remember { mutableStateOf("") }
    var savingMessage by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    val lines = remember { mutableStateListOf<ChatLine>() }
    val mode by modeFlow.collectAsState(initial = AssistantMode.MANUAL)

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text("ARJUN", style = MaterialTheme.typography.headlineLarge)
                    Text("Personal AI Command Centre")
                    Text("Your assistant. Your permissions. Your choice.", style = MaterialTheme.typography.bodySmall)
                }
                item {
                    Text("Operating mode", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AssistantMode.entries.forEach { option ->
                            FilterChip(selected = mode == option, onClick = { onModeSelected(option) }, label = { Text(option.name) })
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { showSettings = !showSettings }) { Text(if (showSettings) "Close AI settings" else "AI settings") }
                        Text(if (ai.hasKey()) "API key saved securely" else "AI setup required", style = MaterialTheme.typography.bodySmall)
                    }
                }
                if (showSettings) {
                    item {
                        OutlinedTextField(baseUrl, { baseUrl = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API base URL (HTTPS)") })
                        OutlinedTextField(model, { model = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Model ID") })
                        OutlinedTextField(apiKey, { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Provider API key") })
                        Button(onClick = {
                            savingMessage = runCatching {
                                ai.save(baseUrl, model, apiKey)
                                apiKey = ""
                                "Saved. Key encrypted with Android Keystore."
                            }.getOrElse { it.message ?: "Could not save settings." }
                        }) { Text("Save AI settings") }
                        Text(savingMessage, style = MaterialTheme.typography.bodySmall)
                        Text("A ChatGPT subscription does not include API credits. Use a provider API key; never paste it into chat.", style = MaterialTheme.typography.bodySmall)
                    }
                }
                item { Text("Conversation", style = MaterialTheme.typography.titleMedium) }
                items(lines) { line ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp)) {
                            Text(if (line.role == "user") "YOU" else "ARJUN", style = MaterialTheme.typography.labelSmall)
                            Text(line.text)
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = prompt, onValueChange = { prompt = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Ask ARJUN") },
                        placeholder = { Text("Explain a coding concept…") }
                    )
                    Button(
                        enabled = prompt.isNotBlank() && !busy,
                        onClick = {
                            lines.add(ChatLine("user", prompt))
                            prompt = ""
                            busy = true
                            onAsk(lines.toList()) { answer ->
                                lines.add(ChatLine("assistant", answer))
                                busy = false
                            }
                        }
                    ) { Text(if (busy) "Thinking…" else "Send") }
                }
                item {
                    Text("Phone actions (user initiated)", style = MaterialTheme.typography.titleMedium)
                    Text("These open another app. ARJUN does not silently capture photos or send messages.", style = MaterialTheme.typography.bodySmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = onOpenCamera) { Text("Open camera") }
                    }
                    OutlinedTextField(website, { website = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Website to open") })
                    OutlinedButton(onClick = { if (website.isNotBlank()) onOpenWeb(website) }) { Text("Open in browser") }
                }
                item {
                    Text("Automation roadmap", style = MaterialTheme.typography.titleMedium)
                    Text("WhatsApp draft/review, app shortcuts, accessibility-based UI actions, browser filtering and media controls remain gated until each permission and action flow is implemented and tested.")
                }
            }
        }
    }
}
