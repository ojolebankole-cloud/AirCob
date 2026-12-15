package com.koledev.aircob.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class MusicDiscoveryTrack(
    val title: String,
    val artist: String,
    val album: String,
    val artwork: String,
    val url: String,
    val previewUrl: String?
)

/** Uses Apple's public iTunes Search API for discovery metadata; no API key is required. */
object MusicDiscoveryRepository {
    suspend fun search(term: String): List<MusicDiscoveryTrack> = withContext(Dispatchers.IO) {
        val query = term.trim().ifBlank { "new music" }
        val endpoint = "https://itunes.apple.com/search?term=${URLEncoder.encode(query, "UTF-8")}&entity=song&limit=18"
        val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
            connectTimeout = 9000
            readTimeout = 12000
            setRequestProperty("User-Agent", "Aircob/1.0 Android")
        }
        try {
            if (connection.responseCode !in 200..299) throw IllegalStateException("Music search is temporarily unavailable (${connection.responseCode}).")
            val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
            val results = json.optJSONArray("results") ?: return@withContext emptyList()
            buildList {
                for (i in 0 until results.length()) {
                    val item = results.optJSONObject(i) ?: continue
                    val title = item.optString("trackName").takeIf { it.isNotBlank() } ?: continue
                    add(MusicDiscoveryTrack(
                        title = title,
                        artist = item.optString("artistName", "Unknown artist"),
                        album = item.optString("collectionName", "Single"),
                        artwork = item.optString("artworkUrl100"),
                        url = item.optString("trackViewUrl"),
                        previewUrl = item.optString("previewUrl").takeIf { it.startsWith("http") }
                    ))
                }
            }
        } finally { connection.disconnect() }
    }
}
