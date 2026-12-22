package org.gluba.app

import org.gluba.app.domain.search.*
import org.junit.Assert.*
import org.junit.Test

class SafetyTest {
    @Test fun limiterBlocksThenRecovers() {
        val limiter = RateLimiter(2, 1_000)
        assertEquals(0L, limiter.tryAcquire(0))
        assertEquals(0L, limiter.tryAcquire(100))
        assertEquals(800L, limiter.tryAcquire(200))
        assertEquals(0L, limiter.tryAcquire(1_000))
    }

    @Test fun onlyWebLinksAreOpened() {
        assertEquals("https://a.example", safeLink("http://a.example"))
        assertNull(safeLink("intent://evil"))
    }
}
