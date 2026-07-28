package com.exiptv.core.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import com.exiptv.core.source.StreamFormat
import com.exiptv.core.source.StreamFormatDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Singleton
@OptIn(UnstableApi::class)
class Media3PlayerController @Inject constructor(
    @ApplicationContext private val context: Context,
) : PlayerController {

    private val _state = MutableStateFlow(PlaybackState())
    override val state: StateFlow<PlaybackState> = _state.asStateFlow()

    private var items: List<PlayRequestItem> = emptyList()

    /** Lazy, damit der Player erst bei der ersten Wiedergabe entsteht (Low-End-Geraete). */
    private val exoPlayer: ExoPlayer by lazy { buildPlayer() }

    override val player: Player
        get() = exoPlayer

    private fun buildPlayer(): ExoPlayer {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(USER_AGENT)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)
            .setAllowCrossProtocolRedirects(true)
        val dataSourceFactory = DefaultDataSource.Factory(context, httpFactory)

        return ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory))
            .build()
            .apply { addListener(PlayerListener()) }
    }

    override fun play(items: List<PlayRequestItem>, startIndex: Int) {
        if (items.isEmpty()) return
        this.items = items
        val safeIndex = startIndex.coerceIn(0, items.lastIndex)

        val unsupported = items[safeIndex]
            .takeIf { StreamFormatDetector.detect(it.streamUrl) == StreamFormat.RTSP }
        if (unsupported != null) {
            _state.value = PlaybackState(
                currentItem = unsupported,
                errorMessage = "RTSP-Streams werden noch nicht unterstuetzt",
            )
            return
        }

        _state.value = PlaybackState(currentItem = items[safeIndex], isBuffering = true)

        exoPlayer.setMediaItems(items.map { it.toMediaItem() }, safeIndex, 0L)
        exoPlayer.playWhenReady = true
        exoPlayer.prepare()
    }

    override fun retry() {
        _state.value = _state.value.copy(errorMessage = null, isBuffering = true)
        exoPlayer.prepare()
        exoPlayer.play()
    }

    override fun stop() {
        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        _state.value = PlaybackState()
    }

    override fun release() {
        exoPlayer.release()
    }

    private fun PlayRequestItem.toMediaItem(): MediaItem {
        val mimeType = when (StreamFormatDetector.detect(streamUrl)) {
            StreamFormat.HLS -> MimeTypes.APPLICATION_M3U8
            StreamFormat.DASH -> MimeTypes.APPLICATION_MPD
            StreamFormat.RTSP, StreamFormat.PROGRESSIVE -> null
        }
        return MediaItem.Builder()
            .setUri(streamUrl)
            .setMediaId(id.toString())
            .setMimeType(mimeType)
            .setMediaMetadata(MediaMetadata.Builder().setTitle(name).build())
            .build()
    }

    private inner class PlayerListener : Player.Listener {

        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val current = mediaItem?.mediaId?.toLongOrNull()
                ?.let { id -> items.firstOrNull { it.id == id } }
            if (current != null) {
                _state.value = _state.value.copy(currentItem = current, errorMessage = null)
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.value = _state.value.copy(isBuffering = playbackState == Player.STATE_BUFFERING)
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.value = _state.value.copy(isPlaying = isPlaying)
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.value = _state.value.copy(
                isBuffering = false,
                isPlaying = false,
                errorMessage = error.toGermanMessage(),
            )
        }
    }

    private fun PlaybackException.toGermanMessage(): String = when (errorCode) {
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
        -> "Keine Verbindung zum Server"

        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
        -> "Server hat den Stream abgelehnt (HTTP-Fehler)"

        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND,
        -> "Stream nicht gefunden"

        PlaybackException.ERROR_CODE_PARSING_CONTAINER_MALFORMED,
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_MALFORMED,
        -> "Streamformat fehlerhaft oder nicht lesbar"

        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED,
        PlaybackException.ERROR_CODE_DECODING_FAILED,
        PlaybackException.ERROR_CODE_DECODING_FORMAT_UNSUPPORTED,
        -> "Dieses Geraet kann das Videoformat nicht dekodieren"

        PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW,
        -> "Live-Fenster verpasst, bitte erneut starten"

        else -> "Wiedergabefehler (${errorCodeName})"
    }

    private companion object {
        const val USER_AGENT = "EXIPTV/3.2"
    }
}
