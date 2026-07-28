package com.exiptv.core.source

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Robuste Auswertung der Xtream-player_api-Antworten.
 * Xtream-Server liefern Zahlen mal als String, mal als Number --
 * deshalb bewusst elementbasiert statt mit festen Datenklassen.
 */
object XtreamJson {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    fun isAuthOk(playerApiResponse: String): Boolean = runCatching {
        val root = json.parseToJsonElement(playerApiResponse).jsonObject
        val userInfo = root["user_info"]?.jsonObject ?: return false
        val auth = userInfo["auth"].asLongOrNull()
        val status = userInfo["status"].asStringOrNull()
        auth == 1L || status.equals("Active", ignoreCase = true)
    }.getOrDefault(false)

    fun parseLiveCategories(response: String): Map<String, String> = runCatching {
        parseArray(response).mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val id = obj["category_id"].asStringOrNull() ?: return@mapNotNull null
            val name = obj["category_name"].asStringOrNull() ?: return@mapNotNull null
            id to name
        }.toMap()
    }.getOrDefault(emptyMap())

    fun parseLiveStreams(
        response: String,
        credentials: XtreamCredentials,
        categories: Map<String, String>,
    ): List<ParsedChannel> = runCatching {
        parseArray(response).mapNotNull { element ->
            val obj = element as? JsonObject ?: return@mapNotNull null
            val streamId = obj["stream_id"].asLongOrNull() ?: return@mapNotNull null
            val name = obj["name"].asStringOrNull() ?: return@mapNotNull null
            ParsedChannel(
                name = name,
                streamUrl = credentials.liveStreamUrl(streamId),
                tvgId = obj["epg_channel_id"].asStringOrNull(),
                logoUrl = obj["stream_icon"].asStringOrNull()?.takeIf { it.isNotBlank() },
                group = obj["category_id"].asStringOrNull()?.let { categories[it] },
                channelNumber = obj["num"].asLongOrNull()?.toInt(),
            )
        }
    }.getOrDefault(emptyList())

    private fun parseArray(response: String): JsonArray {
        val element = json.parseToJsonElement(response)
        return if (element is JsonArray) element.jsonArray else JsonArray(emptyList())
    }

    private fun JsonElement?.asStringOrNull(): String? = runCatching {
        this?.jsonPrimitive?.content?.takeIf { it != "null" }
    }.getOrNull()

    private fun JsonElement?.asLongOrNull(): Long? = runCatching {
        this?.jsonPrimitive?.content?.toLongOrNull()
    }.getOrNull()
}
