package org.gluba.app

import org.gluba.app.domain.search.*
import org.junit.Assert.*
import org.junit.Test

class SearchQueryTest {
    @Test fun blankIsRejected() = assertNull(SearchQuery.from("   ", SearchType.SONG))

    @Test fun whitespaceIsCleaned() =
        assertEquals("daft punk", SearchQuery.from("  daft   punk ", SearchType.ARTIST)?.text)

    @Test fun recentsMoveDuplicateToTop() =
        assertEquals(listOf("A", "b"), addRecent(listOf("b", "a"), "A"))
}
