package org.gluba.app.data.sources

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.gluba.app.domain.search.*
import org.json.JSONObject

/** iTunes Search API: text and store links only, no previews or artwork. */
class AppleSource : MusicSource {
    override val name = "Apple"

    override suspend fun search(query: SearchQuery): List<Track> = withContext(Dispatchers.IO) {
        val attribute = when (query.type) {
            SearchType.SONG -> "songTerm"
            SearchType.ARTIST -> "artistTerm"
            SearchType.ALBUM -> "albumTerm"
        }
        val url = Uri.parse("https://itunes.apple.com/search").buildUpon()
            .appendQueryParameter("term", query.text)
            .appendQueryParameter("media", "music")
            .appendQueryParameter("entity", "song")
            .appendQueryParameter("attribute", attribute)
            .appendQueryParameter("country", "US")
            .appendQueryParameter("limit", "25")
            .build().toString()
        val results = JSONObject(httpGet(url)).getJSONArray("results")
        (0 until results.length()).map { results.getJSONObject(it) }.map { item ->
            Track(
                title = item.optString("trackName"),
                artist = item.optString("artistName"),
                album = item.optString("collectionName"),
                source = name,
                licenceUrl = "",
                pageUrl = item.optString("trackViewUrl"),
                downloadUrl = null,
                storeOnly = true,
            )
        }.filter { it.title.isNotBlank() && it.pageUrl.isNotBlank() }
    }
}
