package com.exiptv.core.source

/** Ergebnis eines Playlist-Imports, unabhaengig von der Quelle (M3U oder Xtream). */
data class ParsedPlaylist(
    val epgUrl: String? = null,
    val channels: List<ParsedChannel> = emptyList(),
)

data class ParsedChannel(
    val name: String,
    val streamUrl: String,
    val tvgId: String? = null,
    val logoUrl: String? = null,
    val group: String? = null,
    val channelNumber: Int? = null,
)
