package com.exiptv.core.source

import java.net.URI
import java.net.URLDecoder

data class XtreamCredentials(
    val portalUrl: String,
    val username: String,
    val password: String,
) {
    val playerApiUrl: String
        get() = "$portalUrl/player_api.php?username=${username.urlEncode()}&password=${password.urlEncode()}"

    fun liveStreamUrl(streamId: Long, container: String = "m3u8"): String =
        "$portalUrl/live/${username.urlEncode()}/${password.urlEncode()}/$streamId.$container"

    fun xmltvUrl(): String =
        "$portalUrl/xmltv.php?username=${username.urlEncode()}&password=${password.urlEncode()}"

    private fun String.urlEncode(): String =
        java.net.URLEncoder.encode(this, Charsets.UTF_8.name())
}

/**
 * Erkennt Xtream-Zugaenge aus Benutzereingaben:
 * - get.php-Links (auch mit prozentkodierten Zugangsdaten)
 * - player_api.php-Links
 * - reine Portal-URLs in Kombination mit separaten Zugangsdaten
 */
object XtreamUrlDetector {

    fun detect(input: String): XtreamCredentials? {
        val trimmed = input.trim()
        val uri = runCatching { URI(trimmed) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return null
        val path = uri.path.orEmpty()
        if (!path.endsWith("/get.php") && !path.endsWith("/player_api.php")) return null

        val query = parseQuery(uri.rawQuery.orEmpty())
        val username = query["username"] ?: return null
        val password = query["password"] ?: return null

        val portBlock = if (uri.port > 0) ":${uri.port}" else ""
        val basePath = path.substringBeforeLast('/')
        val portal = "$scheme://${uri.host}$portBlock$basePath".trimEnd('/')

        return XtreamCredentials(portalUrl = portal, username = username, password = password)
    }

    fun fromPortal(portal: String, username: String, password: String): XtreamCredentials? {
        val cleaned = portal.trim().trimEnd('/')
        val uri = runCatching { URI(cleaned) }.getOrNull() ?: return null
        val scheme = uri.scheme?.lowercase()
        if (scheme != "http" && scheme != "https") return null
        if (uri.host.isNullOrBlank() || username.isBlank() || password.isBlank()) return null
        return XtreamCredentials(cleaned, username.trim(), password.trim())
    }

    private fun parseQuery(rawQuery: String): Map<String, String> =
        rawQuery.split('&')
            .filter { it.isNotBlank() }
            .mapNotNull { pair ->
                val idx = pair.indexOf('=')
                if (idx <= 0) return@mapNotNull null
                val key = pair.substring(0, idx)
                val value = URLDecoder.decode(pair.substring(idx + 1), Charsets.UTF_8.name())
                key to value
            }
            .toMap()
}
