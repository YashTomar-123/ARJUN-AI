package com.arjun.commandcentre.ai

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URI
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
        val normalizedBaseUrl = normalizeBaseUrl(baseUrl)
        val normalizedModel = model.trim()
        require(normalizedModel.isNotBlank() && normalizedModel.length <= 100) {
            "Model name must be between 1 and 100 characters."
        }
        require(apiKey.isNotBlank() && apiKey.length <= 4096) {
            "API key must be between 1 and 4096 characters."
        }

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getKey())
        val encrypted = cipher.doFinal(apiKey.toByteArray(Charsets.UTF_8))
        prefs.edit()
            .putString("base_url", normalizedBaseUrl)
            .putString("model", normalizedModel)
            .putString("key_iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .putString("key_ciphertext", Base64.encodeToString(encrypted, Base64.NO_WRAP))
            .apply()
    }

    private fun normalizeBaseUrl(raw: String): String {
        val value = raw.trim().trimEnd('/')
        val uri = runCatching { URI(value) }
            .getOrElse { throw IllegalArgumentException("Enter a valid HTTPS API base URL.") }
        require(
            uri.scheme.equals("https", ignoreCase = true) &&
                !uri.host.isNullOrBlank() &&
                uri.userInfo == null &&
                uri.query == null &&
                uri.fragment == null
        ) { "API endpoint must be a valid HTTPS URL without username, password, query or fragment." }
        require(uri.host.lowercase() !in setOf("localhost", "127.0.0.1", "::1")) {
            "Local endpoints are not supported by this online API setting."
        }
        return uri.normalize().toASCIIString().trimEnd('/')
    }

    fun baseUrl(): String = prefs.getString("base_url", "https://api.openai.com/v1")
        ?: "https://api.openai.com/v1"

    fun model(): String = prefs.getString("model", "gpt-4o-mini") ?: "gpt-4o-mini"

    fun hasKey(): Boolean = prefs.contains("key_ciphertext") && prefs.contains("key_iv")

    fun clearKey() {
        prefs.edit().remove("key_iv").remove("key_ciphertext").apply()
        runCatching {
            KeyStore.getInstance("AndroidKeyStore").apply { load(null) }.deleteEntry(alias)
        }
    }

    private fun apiKey(): String {
        val ivText = prefs.getString("key_iv", null)
            ?: throw IllegalStateException("Saved API key is incomplete. Save it again in AI settings.")
        val dataText = prefs.getString("key_ciphertext", null)
            ?: throw IllegalStateException("Saved API key is missing. Add it again in AI settings.")
        val iv = Base64.decode(ivText, Base64.NO_WRAP)
        val data = Base64.decode(dataText, Base64.NO_WRAP)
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

        val endpoint = URL(baseUrl() + "/chat/completions")
        val connection = (endpoint.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 15000
            readTimeout = 45000
            doOutput = true
            useCaches = false
            instanceFollowRedirects = false
            setRequestProperty("Content-Type", "application/json")
            setRequestProperty("Authorization", "Bearer ${apiKey()}")
        }
        try {
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(response).optJSONObject("error")?.optString("message")
                }.getOrNull()?.takeIf { it.isNotBlank() && it != "null" }
                throw IllegalStateException(
                    "AI provider error ($status): ${message ?: response.take(300).ifBlank { "No response body." }}"
                )
            }
            require(response.isNotBlank()) { "AI provider returned an empty response." }
            JSONObject(response).getJSONArray("choices").getJSONObject(0)
                .getJSONObject("message").getString("content")
        } finally {
            connection.disconnect()
        }
    }
}
