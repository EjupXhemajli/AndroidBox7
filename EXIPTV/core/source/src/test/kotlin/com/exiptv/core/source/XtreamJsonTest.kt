package com.exiptv.core.source

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class XtreamJsonTest {

    private val creds = XtreamCredentials("http://p.example", "u", "p")

    @Test
    fun `auth wird erkannt bei Zahl und String`() {
        assertTrue(XtreamJson.isAuthOk("""{"user_info":{"auth":1,"status":"Active"}}"""))
        assertTrue(XtreamJson.isAuthOk("""{"user_info":{"auth":"1"}}"""))
        assertFalse(XtreamJson.isAuthOk("""{"user_info":{"auth":0,"status":"Expired"}}"""))
        assertFalse(XtreamJson.isAuthOk("kein json"))
    }

    @Test
    fun `Kategorien werden gemappt`() {
        val categories = XtreamJson.parseLiveCategories(
            """[{"category_id":"7","category_name":"Sport"},{"category_id":8,"category_name":"News"}]""",
        )
        assertEquals("Sport", categories["7"])
        assertEquals("News", categories["8"])
    }

    @Test
    fun `Streams mit gemischten Typen werden geparst`() {
        val channels = XtreamJson.parseLiveStreams(
            """[
              {"num":1,"name":"Kanal A","stream_id":100,"stream_icon":"http://i/a.png","epg_channel_id":"a.de","category_id":"7"},
              {"num":"2","name":"Kanal B","stream_id":"200","stream_icon":"","epg_channel_id":null,"category_id":"9"}
            ]""",
            creds,
            mapOf("7" to "Sport"),
        )
        assertEquals(2, channels.size)
        assertEquals("http://p.example/live/u/p/100.m3u8", channels[0].streamUrl)
        assertEquals("Sport", channels[0].group)
        assertEquals(2, channels[1].channelNumber)
        assertEquals(null, channels[1].logoUrl)
        assertEquals(null, channels[1].group)
    }

    @Test
    fun `Fehlerantwort ergibt leere Liste`() {
        assertEquals(0, XtreamJson.parseLiveStreams("""{"error":"x"}""", creds, emptyMap()).size)
    }
}
