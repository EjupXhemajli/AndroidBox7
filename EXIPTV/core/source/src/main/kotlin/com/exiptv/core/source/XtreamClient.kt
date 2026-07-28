package com.exiptv.core.source

import java.io.IOException

/** Laedt Live-Kategorien und Live-Sender eines Xtream-Portals. */
class XtreamClient(private val fetcher: ContentFetcher) {

    /** Prueft die Zugangsdaten ueber player_api. Wirft [IOException] bei Netzfehlern. */
    suspend fun probe(credentials: XtreamCredentials): Boolean {
        val response = fetcher.fetchText(credentials.playerApiUrl)
        return XtreamJson.isAuthOk(response)
    }

    suspend fun loadLivePlaylist(credentials: XtreamCredentials): ParsedPlaylist {
        if (!probe(credentials)) {
            throw IOException("Anmeldung am Xtream-Portal fehlgeschlagen (Zugangsdaten pruefen)")
        }
        val categories = XtreamJson.parseLiveCategories(
            fetcher.fetchText("${credentials.playerApiUrl}&action=get_live_categories"),
        )
        val channels = XtreamJson.parseLiveStreams(
            fetcher.fetchText("${credentials.playerApiUrl}&action=get_live_streams"),
            credentials,
            categories,
        )
        return ParsedPlaylist(epgUrl = credentials.xmltvUrl(), channels = channels)
    }
}
