package com.exiptv.core.player

/** Ein abspielbarer Eintrag, unabhaengig von der Datenbankschicht. */
data class PlayRequestItem(
    val id: Long,
    val name: String,
    val streamUrl: String,
)

data class PlaybackState(
    val currentItem: PlayRequestItem? = null,
    val isBuffering: Boolean = false,
    val isPlaying: Boolean = false,
    val errorMessage: String? = null,
)
