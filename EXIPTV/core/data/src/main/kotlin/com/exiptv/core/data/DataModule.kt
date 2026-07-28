package com.exiptv.core.data

import android.content.Context
import androidx.room.Room
import com.exiptv.core.source.ContentFetcher
import com.exiptv.core.source.HttpContentFetcher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): ExIptvDatabase =
        Room.databaseBuilder(context, ExIptvDatabase::class.java, "exiptv.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun provideSourceDao(db: ExIptvDatabase): SourceDao = db.sourceDao()

    @Provides
    fun provideChannelDao(db: ExIptvDatabase): ChannelDao = db.channelDao()

    @Provides
    @Singleton
    fun provideContentFetcher(): ContentFetcher = HttpContentFetcher()
}
