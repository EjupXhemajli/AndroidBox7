package com.exiptv.app

import androidx.lifecycle.ViewModel
import androidx.media3.common.Player
import com.exiptv.core.data.ChannelEntity
import com.exiptv.core.player.PlayRequestItem
import com.exiptv.core.player.PlaybackState
import com.exiptv.core.player.PlayerController
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.StateFlow

/**
 * Duenne Schicht ueber dem Singleton-PlayerController: der eigentliche
 * Wiedergabezustand lebt im Controller und ueberlebt damit Navigation,
 * Shell-Wechsel und Konfigurationsaenderungen.
 */
@HiltViewModel
class PlaybackViewModel @Inject constructor(
    private val controller: PlayerController,
) : ViewModel() {

    val state: StateFlow<PlaybackState> = controller.state

    val player: Player
        get() = controller.player

    /** Startet die Wiedergabe innerhalb der uebergebenen Senderliste (Vor/Zurueck = Zapping). */
    fun playFrom(channels: List<ChannelEntity>, startIndex: Int) {
        controller.play(
            items = channels.map { PlayRequestItem(id = it.id, name = it.name, streamUrl = it.streamUrl) },
            startIndex = startIndex,
        )
    }

    fun retry() = controller.retry()

    fun stop() = controller.stop()
}
