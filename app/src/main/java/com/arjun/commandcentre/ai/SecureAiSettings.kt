package com.arjun.commandcentre.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.spec.GCMParameterSpec
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SecureAiSettings(context: Context) {
    private val prefs = context.getSharedPreferences("arjun_secure_settings", Context.MODE_PRIVATE)
    private val alias = "arjun_ai_settings_key"

    fun save(baseUrl: String, model: String, apiKey: String) {
        require(baseUrl.startsWith("https://")) { "AI endpoint must use HTTPS." }
        require(model.isNotBlank()) { "Model name is required." }
        require(apiKey.isNotBlank()) { "API key is required." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val encrypted = cipher.doFinal(apiKey.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString("base_url", baseUrl.trim().trimEnd('/'))
            .putString("model", model.trim())
            .putString("key_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("key_ciphertext", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    fun baseUrl(): String = prefs.getString("base_url", "https://api.openai.com/v1")!!
    fun model(): String = prefs.getString("model", "gpt-4o-mini")!!
    fun hasKey(): Boolean = prefs.contains("key_ciphertext")

    private fun apiKey(): String {
        val iv = Base64.decode(prefs.getString("key_iv", null), Base64.NO_WRAP)
        val data = Base64.decode(prefs.getString("key_ciphertext", null), Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, getKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(data), Charsets.UTF_8)
    }

    private fun getKey(): javax.crypto.SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(alias, null) as? javax.crypto.SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(alias, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setRandomizedEncryptionRequired(true)
                .build()
        )
        return generator.generateKey()
    }

    suspend fun ask(systemPrompt: String, history: List<Pair<String, String>>): String = withContext(Dispatchers.IO) {
        require(hasKey()) { "AI setup required: add your provider API key in Settings." }
        val messages = JSONArray().put(JSONObject().put("role", "system").put("content", systemPrompt))
        history.takeLast(20).forEach { (role, content) ->
            if (role == "user" || role == "assistant") {
                messages.put(JSONObject().put("role", role).put("content", content.take(8000)))
            }
        }
        val body = JSONObject()
            .put("model", model())
            .put("messages", messages)
            .put("temperature", 0.4)
            .put("stream", false)
        val endpoint = baseUrl() + "/chat/completions"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 45000
            doOutput = true
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer ${apiKey()}")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream.bufferedReader().use { it.readText() }
            if (status !in 200..299) {
                val message = runCatching { JSONObject(response).optJSONObject("error")?.optString("message") }.getOrNull()
                throw IllegalStateException("AI provider error ($status): ${message ?: response.take(300)}")
            }
            JSONObject(response).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
        } finally {
            connection.disconnect()
        }
    }
}
