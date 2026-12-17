package com.arjun.commandcentre.core

interface AiModel {
    suspend fun isAvailable(): Boolean
    suspend fun generate(prompt: String): String
}

/** Online -> on-device -> transparent fallback. */
class ModelRouter(private val online: AiModel?, private val onDevice: AiModel?) {
    suspend fun respond(prompt: String, onlineAllowed: Boolean): Pair<String, ModelSource> {
        if (onlineAllowed && online?.isAvailable() == true) {
            runCatching { online.generate(prompt) }.getOrNull()
                ?.let { return it to ModelSource.ONLINE }
        }
        if (onDevice?.isAvailable() == true) {
            runCatching { onDevice.generate(prompt) }.getOrNull()
                ?.let { return it to ModelSource.ON_DEVICE }
        }
        return "AI model abhi available nahi hai. Main offline basic functions tak limited hoon." to
            ModelSource.OFFLINE_FALLBACK
    }
}
