package com.exiptv.core.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [SourceEntity::class, ChannelEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ExIptvDatabase : RoomDatabase() {
    abstract fun sourceDao(): SourceDao
    abstract fun channelDao(): ChannelDao
}
