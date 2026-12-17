package com.arjun.commandcentre.core

import kotlinx.coroutines.CancellationException

interface AiModel {
    suspend fun isAvailable(): Boolean
    suspend fun generate(prompt: String): String
}

/** Tries the selected route in order and never lets provider failures crash the app. */
class ModelRouter(private val online: AiModel?, private val onDevice: AiModel?) {
    suspend fun respond(prompt: String, onlineAllowed: Boolean): Pair<String, ModelSource> {
        if (onlineAllowed) tryModel(online, prompt)?.let { return it to ModelSource.ONLINE }
        tryModel(onDevice, prompt)?.let { return it to ModelSource.ON_DEVICE }
        return "AI model abhi available nahi hai. Main offline basic functions tak limited hoon." to
            ModelSource.OFFLINE_FALLBACK
    }

    private suspend fun tryModel(model: AiModel?, prompt: String): String? {
        if (model == null) return null
        return try {
            if (!model.isAvailable()) null else model.generate(prompt).takeIf { it.isNotBlank() }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        }
    }
}
