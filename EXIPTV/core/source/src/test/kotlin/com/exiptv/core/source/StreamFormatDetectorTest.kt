package com.exiptv.core.source

import org.junit.Assert.assertEquals
import org.junit.Test

class StreamFormatDetectorTest {

    @Test
    fun `m3u8 wird als HLS erkannt`() {
        assertEquals(StreamFormat.HLS, StreamFormatDetector.detect("http://s/live/u/p/42.m3u8"))
    }

    @Test
    fun `Query-Parameter stoeren die Erkennung nicht`() {
        assertEquals(StreamFormat.HLS, StreamFormatDetector.detect("http://s/x.M3U8?token=abc.ts"))
    }

    @Test
    fun `mpd wird als DASH erkannt`() {
        assertEquals(StreamFormat.DASH, StreamFormatDetector.detect("https://s/pfad/manifest.mpd"))
    }

    @Test
    fun `ts-Streams laufen als PROGRESSIVE`() {
        assertEquals(StreamFormat.PROGRESSIVE, StreamFormatDetector.detect("http://s/live/u/p/42.ts"))
    }

    @Test
    fun `rtsp wird erkannt`() {
        assertEquals(StreamFormat.RTSP, StreamFormatDetector.detect("rtsp://cam.local/stream"))
    }

    @Test
    fun `URL ohne Endung ist PROGRESSIVE`() {
        assertEquals(StreamFormat.PROGRESSIVE, StreamFormatDetector.detect("http://s/kanal/99"))
    }
}
