package com.arjun.commandcentre.core

enum class ActionRisk { ROUTINE, SENSITIVE, DESTRUCTIVE, PROHIBITED }
enum class ModelSource { ONLINE, ON_DEVICE, OFFLINE_FALLBACK }

data class AssistantRequest(val text: String, val includeLongTermMemory: Boolean = true)
data class AssistantReply(val text: String, val source: ModelSource, val requiresApproval: Boolean = false)
data class MemoryItem(
    val id: String, val category: String, val content: String,
    val createdAtEpochMs: Long, val isSensitive: Boolean = false
)
data class ToolAction(val id: String, val name: String, val description: String, val risk: ActionRisk)
