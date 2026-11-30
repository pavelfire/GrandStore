package com.vk.directop.grandstore.di

import android.content.Context
import androidx.room.Room
import com.vk.directop.grandstore.detailcard.data.local.AppDatabase
import com.vk.directop.grandstore.detailcard.data.local.AppDetailsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "grand_store.db",
    ).build()

    @Provides
    fun provideAppDetailsDao(database: AppDatabase): AppDetailsDao = database.appDetailsDao()
}
