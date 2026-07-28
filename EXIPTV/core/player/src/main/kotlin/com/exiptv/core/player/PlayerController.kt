package com.exiptv.core.player

import androidx.media3.common.Player
import kotlinx.coroutines.flow.StateFlow

/**
 * Zentrale Wiedergabesteuerung. Als Singleton ausgelegt, damit der laufende
 * Stream Navigations-, Eingabe- und Konfigurationswechsel ueberlebt
 * (Akzeptanzkriterien 6-8 der Geraeteanpassung).
 */
interface PlayerController {
    val state: StateFlow<PlaybackState>

    /** Der Media3-Player fuer die Anbindung an eine PlayerView. */
    val player: Player

    /** Setzt eine Senderliste als Playlist und startet beim gewuenschten Index (Zapping via Vor/Zurueck). */
    fun play(items: List<PlayRequestItem>, startIndex: Int)

    fun retry()
    fun stop()
    fun release()
}
