package com.exiptv.core.data

import android.content.Context
import android.net.Uri
import com.exiptv.core.source.ContentFetcher
import com.exiptv.core.source.M3uParser
import com.exiptv.core.source.ParsedPlaylist
import com.exiptv.core.source.XtreamClient
import com.exiptv.core.source.XtreamCredentials
import com.exiptv.core.source.XtreamUrlDetector
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

@Singleton
class SourceRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sourceDao: SourceDao,
    private val channelDao: ChannelDao,
    private val fetcher: ContentFetcher,
) {
    val sources: Flow<List<SourceEntity>> = sourceDao.observeAll()
    val channels: Flow<List<ChannelEntity>> = channelDao.observeAll()

    /**
     * Legt eine Quelle aus einer URL an. get.php-/player_api.php-Links werden
     * automatisch als Xtream-Zugang erkannt (inkl. prozentkodierter Zugangsdaten).
     */
    suspend fun addUrlSource(name: String, url: String): Long {
        val xtream = XtreamUrlDetector.detect(url)
        val entity = if (xtream != null) {
            SourceEntity(
                name = name,
                type = SourceType.XTREAM,
                location = xtream.portalUrl,
                username = xtream.username,
                password = xtream.password,
            )
        } else {
            SourceEntity(name = name, type = SourceType.M3U_URL, location = url.trim())
        }
        return sourceDao.insert(entity)
    }

    suspend fun addXtreamSource(name: String, portal: String, username: String, password: String): Long {
        val creds = XtreamUrlDetector.fromPortal(portal, username, password)
            ?: throw IOException("Ungueltige Portal-URL oder fehlende Zugangsdaten")
        return sourceDao.insert(
            SourceEntity(
                name = name,
                type = SourceType.XTREAM,
                location = creds.portalUrl,
                username = creds.username,
                password = creds.password,
            ),
        )
    }

    /** Speichert eingefuegten M3U-Text als interne Datei (nicht in SQLite, wegen Cursor-Limits). */
    suspend fun addTextSource(name: String, m3uText: String): Long = withContext(Dispatchers.IO) {
        val id = sourceDao.insert(SourceEntity(name = name, type = SourceType.M3U_TEXT, location = ""))
        val file = textFile(id)
        file.parentFile?.mkdirs()
        file.writeText(m3uText)
        sourceDao.byId(id)?.let { sourceDao.update(it.copy(location = file.absolutePath)) }
        id
    }

    /**
     * Erwartet eine SAF-Dokument-URI (mit uebernommener dauerhafter Berechtigung)
     * ODER einen absoluten Dateipfad aus dem eingebauten TV-Dateibrowser.
     */
    suspend fun addFileSource(name: String, uriOrPath: String): Long =
        sourceDao.insert(SourceEntity(name = name, type = SourceType.M3U_FILE, location = uriOrPath))

    suspend fun deleteSource(id: Long) = withContext(Dispatchers.IO) {
        textFile(id).delete()
        sourceDao.delete(id) // Sender fallen per ON DELETE CASCADE mit weg.
    }

    /** Fuehrt den Import aus. Gibt die Senderanzahl zurueck oder wirft eine Exception. */
    suspend fun importSource(id: Long): Int = withContext(Dispatchers.IO) {
        val source = sourceDao.byId(id) ?: throw IOException("Quelle nicht gefunden")
        sourceDao.update(source.copy(status = SourceStatus.IMPORTING, errorMessage = null))

        try {
            val playlist = loadPlaylist(source)
            val entities = playlist.channels.mapIndexed { index, parsed ->
                ChannelEntity(
                    sourceId = id,
                    name = parsed.name,
                    streamUrl = parsed.streamUrl,
                    tvgId = parsed.tvgId,
                    logoUrl = parsed.logoUrl,
                    groupTitle = parsed.group,
                    channelNumber = parsed.channelNumber,
                    sortIndex = index,
                )
            }
            channelDao.replaceForSource(id, entities)
            sourceDao.update(
                source.copy(
                    status = SourceStatus.OK,
                    errorMessage = null,
                    channelCount = entities.size,
                    epgUrl = playlist.epgUrl ?: source.epgUrl,
                    lastImportAt = System.currentTimeMillis(),
                ),
            )
            entities.size
        } catch (e: Exception) {
            sourceDao.update(
                source.copy(status = SourceStatus.ERROR, errorMessage = e.message ?: e.javaClass.simpleName),
            )
            throw e
        }
    }

    private suspend fun loadPlaylist(source: SourceEntity): ParsedPlaylist = when (source.type) {
        SourceType.M3U_URL -> M3uParser.parse(fetcher.fetchText(source.location))

        SourceType.M3U_TEXT -> M3uParser.parse(readInternalFile(source.location))

        SourceType.M3U_FILE -> M3uParser.parse(readDocument(source.location))

        SourceType.XTREAM -> {
            val creds = XtreamCredentials(
                portalUrl = source.location,
                username = source.username.orEmpty(),
                password = source.password.orEmpty(),
            )
            XtreamClient(fetcher).loadLivePlaylist(creds)
        }
    }

    private fun readInternalFile(path: String): String {
        val file = File(path)
        if (!file.exists()) throw IOException("Gespeicherte Playlist nicht mehr vorhanden")
        return file.readText()
    }

    private fun readDocument(uriOrPath: String): String {
        // Absoluter Pfad aus dem eingebauten TV-Dateibrowser
        if (uriOrPath.startsWith("/")) {
            val file = File(uriOrPath)
            if (!file.canRead()) throw IOException("Datei nicht lesbar: $uriOrPath")
            return file.readText()
        }
        // SAF-Dokument-URI
        val uri = Uri.parse(uriOrPath)
        val stream = context.contentResolver.openInputStream(uri)
            ?: throw IOException("Datei konnte nicht geoeffnet werden (Berechtigung entzogen?)")
        return stream.use { it.readBytes().toString(Charsets.UTF_8) }
    }

    private fun textFile(id: Long): File = File(context.filesDir, "sources/source_$id.m3u")
}
