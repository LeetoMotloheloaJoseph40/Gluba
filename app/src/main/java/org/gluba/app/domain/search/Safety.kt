package org.gluba.app.domain.search

/** Allows at most [maxRequests] in any [windowMs] period. */
class RateLimiter(private val maxRequests: Int, private val windowMs: Long) {
    private val times = ArrayDeque<Long>()

    /** Returns 0 if allowed, otherwise the milliseconds to wait. */
    fun tryAcquire(now: Long): Long {
        while (times.isNotEmpty() && now - times.first() >= windowMs) times.removeFirst()
        if (times.size >= maxRequests) return windowMs - (now - times.first())
        times.addLast(now)
        return 0
    }
}

/** Returns an https version of a web link, or null for anything else. */
fun safeLink(url: String): String? = when {
    url.startsWith("https://") -> url
    url.startsWith("http://") -> "https://" + url.removePrefix("http://")
    else -> null
}
