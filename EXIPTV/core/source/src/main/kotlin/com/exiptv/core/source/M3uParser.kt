package com.exiptv.core.source

/**
 * Toleranter M3U/M3U8-Parser fuer IPTV-Playlists.
 *
 * Unterstuetzt:
 * - #EXTM3U mit url-tvg / x-tvg-url (EPG-Quelle)
 * - #EXTINF-Attribute: tvg-id, tvg-name, tvg-logo, tvg-chno, group-title
 * - #EXTGRP als Gruppenangabe fuer den folgenden Sender
 * - BOM am Dateianfang, CRLF-Zeilenenden
 * - Ignorieren von #EXTVLCOPT- und #KODIPROP-Zeilen
 * - Deduplizieren identischer Eintraege (gleiche tvg-id UND gleiche Stream-URL)
 */
object M3uParser {

    private val attributeRegex = Regex("""([\w-]+)="([^"]*)"""")

    fun parse(rawText: String): ParsedPlaylist {
        val text = rawText.removePrefix("\uFEFF")
        val lines = text.lineSequence()

        var epgUrl: String? = null
        val channels = ArrayList<ParsedChannel>()
        val seen = HashSet<String>()

        var pendingName: String? = null
        var pendingAttributes: Map<String, String> = emptyMap()
        var pendingGroupOverride: String? = null

        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty()) continue

            when {
                line.startsWith("#EXTM3U") -> {
                    epgUrl = attributeRegex.findAll(line)
                        .firstOrNull { it.groupValues[1] == "url-tvg" || it.groupValues[1] == "x-tvg-url" }
                        ?.groupValues?.get(2)
                        ?.takeIf { it.isNotBlank() }
                        ?.split(',')
                        ?.firstOrNull()
                        ?.trim()
                }

                line.startsWith("#EXTINF") -> {
                    pendingAttributes = attributeRegex.findAll(line)
                        .associate { it.groupValues[1] to it.groupValues[2] }
                    pendingName = line.substringAfterLast(',').trim()
                        .ifEmpty { pendingAttributes["tvg-name"].orEmpty() }
                }

                line.startsWith("#EXTGRP:") -> {
                    pendingGroupOverride = line.removePrefix("#EXTGRP:").trim().ifEmpty { null }
                }

                // Playerspezifische Optionen bewusst ueberspringen.
                line.startsWith("#EXTVLCOPT") || line.startsWith("#KODIPROP") -> Unit

                line.startsWith("#") -> Unit

                else -> {
                    val name = pendingName
                    if (name != null) {
                        val tvgId = pendingAttributes["tvg-id"]?.takeIf { it.isNotBlank() }
                        val dedupKey = "${tvgId.orEmpty()}|$line"
                        if (seen.add(dedupKey)) {
                            channels += ParsedChannel(
                                name = name.ifEmpty { line },
                                streamUrl = line,
                                tvgId = tvgId,
                                logoUrl = pendingAttributes["tvg-logo"]?.takeIf { it.isNotBlank() },
                                group = pendingGroupOverride
                                    ?: pendingAttributes["group-title"]?.takeIf { it.isNotBlank() },
                                channelNumber = pendingAttributes["tvg-chno"]?.trim()?.toIntOrNull(),
                            )
                        }
                    }
                    pendingName = null
                    pendingAttributes = emptyMap()
                    pendingGroupOverride = null
                }
            }
        }

        return ParsedPlaylist(epgUrl = epgUrl, channels = channels)
    }
}
