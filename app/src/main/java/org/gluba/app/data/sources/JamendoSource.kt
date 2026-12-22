package org.gluba.app.data.sources

import android.net.Uri
import android.text.Html
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.gluba.app.domain.search.*
import org.json.JSONObject

class JamendoSource(private val clientId: String) : MusicSource {
    override val name = "Jamendo"

    override suspend fun search(query: SearchQuery): List<Track> = withContext(Dispatchers.IO) {
        check(clientId.isNotBlank()) { "Missing client ID" }
        val url = Uri.parse("https://api.jamendo.com/v3.0/tracks/").buildUpon()
            .appendQueryParameter("client_id", clientId)
            .appendQueryParameter("format", "json")
            .appendQueryParameter("limit", "30")
            .appendQueryParameter(if (query.type == SearchType.SONG) "namesearch" else "search", query.text)
            .build().toString()
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.instanceFollowRedirects = false
        val body = try {
            check(connection.responseCode == HttpURLConnection.HTTP_OK) { "Request refused" }
            connection.inputStream.bufferedReader().use { reader ->
                val text = StringBuilder()
                val buffer = CharArray(8_192)
                while (true) {
                    val count = reader.read(buffer)
                    if (count < 0) break
                    text.append(buffer, 0, count)
                    check(text.length <= 1_000_000) { "Reply too large" }
                }
                text.toString()
            }
        } finally {
            connection.disconnect()
        }
        val json = JSONObject(body)
        // Jamendo reports API errors inside a successful HTTP reply.
        check(json.getJSONObject("headers").getString("status") == "success")
        val results = json.getJSONArray("results")
        (0 until results.length()).map { results.getJSONObject(it) }.map { item ->
            fun clean(key: String) = Html.fromHtml(item.optString(key), Html.FROM_HTML_MODE_LEGACY).toString()
            Track(
                title = clean("name"),
                artist = clean("artist_name"),
                album = clean("album_name"),
                source = name,
                licenceUrl = item.optString("license_ccurl"),
                pageUrl = item.optString("shareurl"),
                downloadUrl = item.optString("audiodownload")
                    .takeIf { item.optBoolean("audiodownload_allowed") && it.isNotBlank() },
            )
        }.filter {
            // "search" also matches tags and other fields, so narrow it here.
            when (query.type) {
                SearchType.SONG -> true
                SearchType.ARTIST -> it.artist.contains(query.text, ignoreCase = true)
                SearchType.ALBUM -> it.album.contains(query.text, ignoreCase = true)
            }
        }
    }
}
