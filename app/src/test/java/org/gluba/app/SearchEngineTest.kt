package org.gluba.app

import kotlinx.coroutines.runBlocking
import org.gluba.app.domain.search.*
import org.junit.Assert.assertEquals
import org.junit.Test

class SearchEngineTest {
    private val track = Track("Song", "Artist", "Album", "Good", "", "https://example.org", null)

    private fun source(label: String, result: () -> List<Track>) = object : MusicSource {
        override val name = label
        override suspend fun search(query: SearchQuery) = result()
    }

    @Test fun oneFailureKeepsOtherResultsWithoutDuplicates() = runBlocking {
        val engine = SearchEngine(listOf(
            source("Good") { listOf(track, track.copy(title = "SONG")) },
            source("Bad") { error("offline") },
        ))
        val outcome = engine.search(SearchQuery("song", SearchType.SONG))
        assertEquals(listOf(track), outcome.tracks)
        assertEquals(listOf("Bad"), outcome.failedSources)
    }
}
