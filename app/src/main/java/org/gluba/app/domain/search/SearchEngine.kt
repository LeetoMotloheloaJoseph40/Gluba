package org.gluba.app.domain.search

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.*

data class Track(
    val title: String,
    val artist: String,
    val album: String,
    val source: String,
    val licenceUrl: String,
    val pageUrl: String,
    val downloadUrl: String?, // null unless the artist allows downloading
    val storeOnly: Boolean = false, // true: a shop page, not free streaming
)

interface MusicSource {
    val name: String
    suspend fun search(query: SearchQuery): List<Track>
}

data class SearchOutcome(val tracks: List<Track>, val failedSources: List<String>)

class SearchEngine(private val sources: List<MusicSource>, private val timeoutMs: Long = 10_000) {
    suspend fun search(query: SearchQuery): SearchOutcome = coroutineScope {
        val replies = sources.map { source ->
            async {
                source.name to try {
                    withTimeoutOrNull(timeoutMs) { source.search(query) }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    null
                }
            }
        }.awaitAll()
        val tracks = replies.flatMap { it.second.orEmpty() }
            .distinctBy { "${it.source}|${it.artist}|${it.title}".lowercase() }
            .sortedByDescending {
                val field = when (query.type) {
                    SearchType.SONG -> it.title
                    SearchType.ARTIST -> it.artist
                    SearchType.ALBUM -> it.album
                }
                field.equals(query.text, ignoreCase = true)
            }
        SearchOutcome(tracks, replies.filter { it.second == null }.map { it.first })
    }
}
