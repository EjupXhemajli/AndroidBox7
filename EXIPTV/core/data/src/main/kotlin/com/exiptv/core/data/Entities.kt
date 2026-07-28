package com.exiptv.core.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class SourceType { M3U_URL, M3U_FILE, M3U_TEXT, XTREAM }

enum class SourceStatus { NEW, IMPORTING, OK, ERROR }

@Entity(tableName = "sources")
data class SourceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: SourceType,
    /** M3U-URL, Datei-URI (SAF) oder interner Dateipfad; bei Xtream die Portal-URL. */
    val location: String,
    val username: String? = null,
    val password: String? = null,
    val epgUrl: String? = null,
    val status: SourceStatus = SourceStatus.NEW,
    val errorMessage: String? = null,
    val channelCount: Int = 0,
    val lastImportAt: Long? = null,
)

@Entity(
    tableName = "channels",
    foreignKeys = [
        ForeignKey(
            entity = SourceEntity::class,
            parentColumns = ["id"],
            childColumns = ["sourceId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sourceId"), Index("groupTitle")],
)
data class ChannelEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceId: Long,
    val name: String,
    val streamUrl: String,
    val tvgId: String? = null,
    val logoUrl: String? = null,
    val groupTitle: String? = null,
    val channelNumber: Int? = null,
    val sortIndex: Int = 0,
)
