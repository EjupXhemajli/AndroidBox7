package com.exiptv.core.source

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request

/** Abstraktion fuer das Laden von Playlist- oder API-Inhalten. */
interface ContentFetcher {
    /** Laedt den Inhalt einer URL als Text. Wirft [IOException] bei Fehlern. */
    suspend fun fetchText(url: String): String
}

class HttpContentFetcher(
    private val client: OkHttpClient = defaultClient(),
    private val maxBytes: Long = DEFAULT_MAX_BYTES,
) : ContentFetcher {

    override suspend fun fetchText(url: String): String = withContext(Dispatchers.IO) {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", USER_AGENT)
            .build()

        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) {
                throw IOException("HTTP ${response.code} beim Laden von $url")
            }
            val body = response.body ?: throw IOException("Leere Antwort von $url")
            val contentLength = body.contentLength()
            if (contentLength > maxBytes) {
                throw IOException("Antwort zu gross (${contentLength / 1_000_000} MB)")
            }
            val bytes = body.byteStream().readNBytesCompat(maxBytes)
            String(bytes, Charsets.UTF_8)
        }
    }

    private fun java.io.InputStream.readNBytesCompat(limit: Long): ByteArray {
        val buffer = java.io.ByteArrayOutputStream()
        val chunk = ByteArray(64 * 1024)
        var total = 0L
        while (true) {
            val read = read(chunk)
            if (read < 0) break
            total += read
            if (total > limit) throw IOException("Antwort ueberschreitet das Limit von ${limit / 1_000_000} MB")
            buffer.write(chunk, 0, read)
        }
        return buffer.toByteArray()
    }

    companion object {
        const val DEFAULT_MAX_BYTES: Long = 100L * 1024 * 1024
        private const val USER_AGENT = "EXIPTV/3.1"

        fun defaultClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }
}
