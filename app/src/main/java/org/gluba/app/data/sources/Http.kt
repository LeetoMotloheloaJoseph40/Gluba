package org.gluba.app.data.sources

import java.net.HttpURLConnection
import java.net.URL

/** Blocking GET with timeouts, no redirects and a size limit. */
internal fun httpGet(url: String): String {
    val connection = URL(url).openConnection() as HttpURLConnection
    connection.connectTimeout = 8_000
    connection.readTimeout = 8_000
    connection.instanceFollowRedirects = false
    return try {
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
}
