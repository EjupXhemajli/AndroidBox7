package com.exiptv.core.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class XtreamUrlDetectorTest {

    @Test
    fun `erkennt get-php-Link`() {
        val creds = XtreamUrlDetector.detect("http://portal.example:8080/get.php?username=max&password=geheim&type=m3u_plus")
        assertNotNull(creds)
        assertEquals("http://portal.example:8080", creds!!.portalUrl)
        assertEquals("max", creds.username)
        assertEquals("geheim", creds.password)
    }

    @Test
    fun `dekodiert prozentkodierte Zugangsdaten`() {
        val creds = XtreamUrlDetector.detect("http://p.example/get.php?username=max%40mail&password=pa%26ss")
        assertEquals("max@mail", creds!!.username)
        assertEquals("pa&ss", creds.password)
    }

    @Test
    fun `erkennt player-api-Link`() {
        val creds = XtreamUrlDetector.detect("https://p.example/player_api.php?username=u&password=p")
        assertEquals("https://p.example", creds!!.portalUrl)
    }

    @Test
    fun `normale M3U-URL ist kein Xtream`() {
        assertNull(XtreamUrlDetector.detect("http://server.example/liste.m3u"))
    }

    @Test
    fun `Portal mit Unterpfad bleibt erhalten`() {
        val creds = XtreamUrlDetector.detect("http://p.example/iptv/get.php?username=u&password=p")
        assertEquals("http://p.example/iptv", creds!!.portalUrl)
    }

    @Test
    fun `fromPortal validiert Eingaben`() {
        assertNotNull(XtreamUrlDetector.fromPortal("http://p.example:8080/", "u", "p"))
        assertNull(XtreamUrlDetector.fromPortal("ftp://p.example", "u", "p"))
        assertNull(XtreamUrlDetector.fromPortal("http://p.example", "", "p"))
    }

    @Test
    fun `Stream-URL wird korrekt gebaut`() {
        val creds = XtreamCredentials("http://p.example:8080", "u", "p")
        assertEquals("http://p.example:8080/live/u/p/42.m3u8", creds.liveStreamUrl(42))
    }
}
