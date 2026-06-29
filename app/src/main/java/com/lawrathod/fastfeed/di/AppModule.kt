package com.lawrathod.fastfeed.di

import android.content.Context
import android.content.pm.PackageManager
import androidx.room.Room
import com.lawrathod.fastfeed.data.local.FastFeedDatabase
import com.lawrathod.fastfeed.data.local.SessionDao
import com.lawrathod.fastfeed.data.repository.AppConfigRepository
import com.lawrathod.fastfeed.data.repository.AppConfigRepositoryImpl
import com.lawrathod.fastfeed.data.repository.SessionRepository
import com.lawrathod.fastfeed.data.repository.SessionRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModuleBinds {
    @Binds
    @Singleton
    abstract fun bindAppConfigRepository(impl: AppConfigRepositoryImpl): AppConfigRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository
}

@Module
@InstallIn(SingletonComponent::class)
object AppModuleProvides {
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): FastFeedDatabase {
        return Room.databaseBuilder(
            context,
            FastFeedDatabase::class.java,
            "fastfeed.db"
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideSessionDao(database: FastFeedDatabase): SessionDao = database.sessionDao()

    @Provides
    fun providePackageManager(@ApplicationContext context: Context): PackageManager = context.packageManager
}
