package org.gluba.app.domain.search

enum class SearchType(val label: String) { SONG("Song"), ARTIST("Artist"), ALBUM("Album") }

data class SearchQuery(val text: String, val type: SearchType) {
    companion object {
        /** Returns null for blank input; trims and collapses whitespace. */
        fun from(raw: String, type: SearchType): SearchQuery? {
            val clean = raw.trim().replace(Regex("\\s+"), " ").take(100)
            return if (clean.isEmpty()) null else SearchQuery(clean, type)
        }
    }
}

/** Newest first, no case-insensitive duplicates, capped at [limit]. */
fun addRecent(recents: List<String>, text: String, limit: Int = 8): List<String> =
    (listOf(text) + recents.filterNot { it.equals(text, ignoreCase = true) }).take(limit)
