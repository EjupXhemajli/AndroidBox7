package com.exiptv.core.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class M3uParserTest {

    @Test
    fun `parst Standardeintrag mit Attributen`() {
        val playlist = M3uParser.parse(
            """
            #EXTM3U
            #EXTINF:-1 tvg-id="ard.de" tvg-logo="http://logo/ard.png" group-title="Vollprogramm" tvg-chno="1",Das Erste
            http://server/ard.m3u8
            """.trimIndent(),
        )
        assertEquals(1, playlist.channels.size)
        val channel = playlist.channels.first()
        assertEquals("Das Erste", channel.name)
        assertEquals("http://server/ard.m3u8", channel.streamUrl)
        assertEquals("ard.de", channel.tvgId)
        assertEquals("http://logo/ard.png", channel.logoUrl)
        assertEquals("Vollprogramm", channel.group)
        assertEquals(1, channel.channelNumber)
    }

    @Test
    fun `liest EPG-Url aus dem Kopf`() {
        val playlist = M3uParser.parse("""#EXTM3U url-tvg="http://epg/guide.xml"""")
        assertEquals("http://epg/guide.xml", playlist.epgUrl)
    }

    @Test
    fun `x-tvg-url wird ebenfalls erkannt und erste Quelle verwendet`() {
        val playlist = M3uParser.parse("""#EXTM3U x-tvg-url="http://a/e.xml,http://b/e.xml"""")
        assertEquals("http://a/e.xml", playlist.epgUrl)
    }

    @Test
    fun `EXTGRP ueberschreibt group-title`() {
        val playlist = M3uParser.parse(
            """
            #EXTM3U
            #EXTINF:-1 group-title="Alt",Sender
            #EXTGRP:Neu
            http://s/1.ts
            """.trimIndent(),
        )
        assertEquals("Neu", playlist.channels.first().group)
    }

    @Test
    fun `VLC- und Kodi-Optionen werden uebersprungen`() {
        val playlist = M3uParser.parse(
            """
            #EXTM3U
            #EXTINF:-1,Sender
            #EXTVLCOPT:http-user-agent=Test
            #KODIPROP:inputstream=adaptive
            http://s/1.ts
            """.trimIndent(),
        )
        assertEquals(1, playlist.channels.size)
        assertEquals("http://s/1.ts", playlist.channels.first().streamUrl)
    }

    @Test
    fun `BOM und CRLF stoeren nicht`() {
        val playlist = M3uParser.parse("\uFEFF#EXTM3U\r\n#EXTINF:-1,S1\r\nhttp://s/1.ts\r\n")
        assertEquals(1, playlist.channels.size)
        assertEquals("S1", playlist.channels.first().name)
    }

    @Test
    fun `identische tvg-id mit identischer URL wird dedupliziert`() {
        val playlist = M3uParser.parse(
            """
            #EXTM3U
            #EXTINF:-1 tvg-id="x",A
            http://s/1.ts
            #EXTINF:-1 tvg-id="x",A Kopie
            http://s/1.ts
            #EXTINF:-1 tvg-id="x",A HD
            http://s/1-hd.ts
            """.trimIndent(),
        )
        assertEquals(2, playlist.channels.size)
    }

    @Test
    fun `Eintrag ohne Attribute verwendet Namen nach dem Komma`() {
        val playlist = M3uParser.parse("#EXTM3U\n#EXTINF:0,Nur Name\nhttp://s/2.ts")
        val channel = playlist.channels.first()
        assertEquals("Nur Name", channel.name)
        assertNull(channel.tvgId)
        assertNull(channel.group)
    }

    @Test
    fun `URL ohne vorheriges EXTINF wird ignoriert`() {
        val playlist = M3uParser.parse("#EXTM3U\nhttp://verwaist/1.ts")
        assertEquals(0, playlist.channels.size)
    }

    @Test
    fun `leere Eingabe ergibt leere Playlist`() {
        val playlist = M3uParser.parse("")
        assertEquals(0, playlist.channels.size)
        assertNull(playlist.epgUrl)
    }
}
