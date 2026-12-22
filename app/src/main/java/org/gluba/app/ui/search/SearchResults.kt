package org.gluba.app.ui.search

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.gluba.app.domain.search.Track
import org.gluba.app.domain.search.safeLink

fun LazyListScope.searchResults(state: SearchState) {
    when (state) {
        SearchState.Idle -> Unit
        SearchState.Loading -> item { LinearProgressIndicator(Modifier.fillMaxWidth().padding(vertical = 16.dp)) }
        is SearchState.Limited -> item {
            Text(
                "Too many searches. Try again in ${state.waitSeconds} seconds.",
                Modifier.padding(vertical = 16.dp),
            )
        }
        is SearchState.Done -> {
            val outcome = state.outcome
            item {
                val message = when {
                    outcome.failedSources.isNotEmpty() ->
                        "Couldn’t reach ${outcome.failedSources.joinToString()}. Check your connection and search again."
                    outcome.tracks.isEmpty() -> "No matches on Jamendo. Try a shorter or different search."
                    else -> "${outcome.tracks.size} results from Jamendo"
                }
                Text(message, Modifier.padding(vertical = 16.dp))
            }
            items(outcome.tracks) { TrackRow(it) }
        }
    }
}

@Composable
private fun TrackRow(track: Track) {
    val links = LocalUriHandler.current
    fun open(url: String) { safeLink(url)?.let { runCatching { links.openUri(it) } } }

    Column(Modifier.fillMaxWidth().padding(vertical = 10.dp)) {
        Text(track.title, fontWeight = FontWeight.Bold)
        Text("${track.artist}, ${track.album.ifBlank { "single" }}")
        Text(if (track.downloadUrl != null) "Streaming and download" else "Streaming only")
        Row {
            TextButton(onClick = { open(track.pageUrl) }) { Text("Listen on ${track.source}") }
            track.downloadUrl?.let { TextButton(onClick = { open(it) }) { Text("Download") } }
        }
        if (track.licenceUrl.isNotBlank()) {
            TextButton(onClick = { open(track.licenceUrl) }) { Text("Licence terms") }
        }
        HorizontalDivider()
    }
}
