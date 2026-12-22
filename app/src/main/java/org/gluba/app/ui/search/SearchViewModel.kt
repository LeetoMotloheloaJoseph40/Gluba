package org.gluba.app.ui.search

import android.os.SystemClock
import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import org.gluba.app.BuildConfig
import org.gluba.app.data.sources.AppleSource
import org.gluba.app.data.sources.JamendoSource
import org.gluba.app.domain.search.*

sealed interface SearchState {
    data object Idle : SearchState
    data object Loading : SearchState
    data class Limited(val waitSeconds: Long) : SearchState
    data class Done(val outcome: SearchOutcome) : SearchState
}

class SearchViewModel : ViewModel() {
    private val engine = SearchEngine(listOf(AppleSource(), JamendoSource(BuildConfig.JAMENDO_CLIENT_ID)))
    private val cache = mutableMapOf<SearchQuery, SearchOutcome>() // memory only, this session
    private val limiter = RateLimiter(maxRequests = 10, windowMs = 60_000)
    private var job: Job? = null

    var state by mutableStateOf<SearchState>(SearchState.Idle)
        private set

    fun search(query: SearchQuery) {
        job?.cancel()
        cache[query]?.let { state = SearchState.Done(it); return }
        val waitMs = limiter.tryAcquire(SystemClock.elapsedRealtime())
        if (waitMs > 0) {
            state = SearchState.Limited((waitMs + 999) / 1000)
            return
        }
        state = SearchState.Loading
        job = viewModelScope.launch {
            val outcome = engine.search(query)
            ensureActive()
            if (outcome.failedSources.isEmpty()) cache[query] = outcome
            state = SearchState.Done(outcome)
        }
    }

    fun clear() {
        job?.cancel()
        state = SearchState.Idle
    }
}
