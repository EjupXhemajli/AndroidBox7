package com.exiptv.core.source

import java.net.URI

enum class StreamFormat { HLS, DASH, RTSP, PROGRESSIVE }

/**
 * Bestimmt das Streamformat anhand der URL (Pfadendung, Schema).
 * Query-Parameter und Gross-/Kleinschreibung werden ignoriert.
 * PROGRESSIVE deckt u. a. MPEG-TS ueber HTTP ab (typisch fuer Xtream-.ts-Streams).
 */
object StreamFormatDetector {

    fun detect(url: String): StreamFormat {
        val trimmed = url.trim()
        if (trimmed.startsWith("rtsp://", ignoreCase = true)) return StreamFormat.RTSP

        val path = runCatching { URI(trimmed).path }.getOrNull() ?: trimmed.substringBefore('?')
        val lower = (path ?: trimmed).lowercase()

        return when {
            lower.endsWith(".m3u8") -> StreamFormat.HLS
            lower.endsWith(".mpd") -> StreamFormat.DASH
            else -> StreamFormat.PROGRESSIVE
        }
    }
}
