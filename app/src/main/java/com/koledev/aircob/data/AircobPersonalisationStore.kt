package com.koledev.aircob.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray

/** Small, versioned local store for home-card layout and an optional private AI proxy URL. */
data class AircobHomeLayout(
    val order: List<String> = listOf("live", "news", "productivity", "week", "stats", "brief", "conversation", "focus"),
    val hidden: Set<String> = emptySet()
) {
    fun normalised(): AircobHomeLayout {
        val valid = listOf("live", "news", "productivity", "week", "stats", "brief", "conversation", "focus")
        val cleanOrder = (order.filter { it in valid } + valid).distinct()
        return copy(order = cleanOrder, hidden = hidden.intersect(valid.toSet()))
    }
}

class AircobPersonalisationStore(context: Context) {
    private val prefs: SharedPreferences = context.applicationContext.getSharedPreferences("aircob_personalisation_v1", Context.MODE_PRIVATE)

    fun loadHomeLayout(): AircobHomeLayout {
        val order = runCatching {
            val array = org.json.JSONArray(prefs.getString(KEY_ORDER, "[]"))
            (0 until array.length()).map { array.optString(it) }
        }.getOrDefault(emptyList())
        val hidden = runCatching { prefs.getStringSet(KEY_HIDDEN, emptySet())?.toSet() ?: emptySet() }.getOrDefault(emptySet())
        return AircobHomeLayout(order, hidden).normalised()
    }

    fun saveHomeLayout(layout: AircobHomeLayout): Boolean {
        val safe = layout.normalised()
        val array = JSONArray().apply { safe.order.forEach { put(it) } }
        return prefs.edit().putString(KEY_ORDER, array.toString()).putStringSet(KEY_HIDDEN, safe.hidden).commit()
    }

    fun loadAiEndpoint(): String = prefs.getString(KEY_AI_ENDPOINT, "").orEmpty()

    fun saveAiEndpoint(value: String): Boolean {
        val clean = value.trim()
        if (clean.isNotEmpty()) {
            val valid = runCatching { java.net.URI(clean).scheme.equals("https", true) && !java.net.URI(clean).host.isNullOrBlank() }.getOrDefault(false)
            if (!valid) return false
        }
        return prefs.edit().putString(KEY_AI_ENDPOINT, clean).commit()
    }

    companion object {
        private const val KEY_ORDER = "home_card_order"
        private const val KEY_HIDDEN = "home_card_hidden"
        private const val KEY_AI_ENDPOINT = "ai_proxy_endpoint"
    }
}

/** Optional OpenAI-compatible/custom HTTPS proxy. No provider API key is stored in the APK. */
object AircobAiGateway {
    suspend fun ask(endpoint: String, prompt: String, profileContext: String): String = withContext(Dispatchers.IO) {
        val cleanEndpoint = endpoint.trim()
        val uri = runCatching { java.net.URI(cleanEndpoint) }.getOrNull()
            ?: throw IllegalStateException("Connect a secure AI endpoint in Personalisation Studio first.")
        if (!uri.scheme.equals("https", true) || uri.host.isNullOrBlank()) {
            throw IllegalStateException("Aircob only accepts an HTTPS AI endpoint.")
        }
        val connection = (java.net.URL(cleanEndpoint).openConnection() as java.net.HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 12000
            readTimeout = 25000
            doOutput = true
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }
        try {
            val body = org.json.JSONObject()
                .put("input", prompt)
                .put("context", profileContext)
                .put("app", "Aircob")
            connection.outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val raw = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (code !in 200..299) throw IllegalStateException("AI service returned HTTP $code. Check the endpoint and service logs.")
            val json = org.json.JSONObject(raw)
            val reply = json.optString("reply").takeIf { it.isNotBlank() }
                ?: json.optString("output").takeIf { it.isNotBlank() }
                ?: json.optString("text").takeIf { it.isNotBlank() }
                ?: json.optJSONObject("choices")?.optJSONArray("messages")?.optJSONObject(0)?.optString("content")
                ?: json.optJSONArray("choices")?.optJSONObject(0)?.optJSONObject("message")?.optString("content")
                ?: json.optJSONObject("data")?.optString("reply")
            reply?.takeIf { it.isNotBlank() } ?: throw IllegalStateException("The AI endpoint responded, but its JSON did not contain reply, output, text, or OpenAI-compatible choices[0].message.content.")
        } finally {
            connection.disconnect()
        }
    }
}
