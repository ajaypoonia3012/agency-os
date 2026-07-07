package com.example.agencyos.core.files.di

import android.content.Context
import com.example.agencyos.core.files.FileManager
import com.example.agencyos.core.files.PlatformFileManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object FilesModule {

    @Provides
    @Singleton
    fun provideFileManager(
        @ApplicationContext context: Context
    ): PlatformFileManager {
        return FileManager(context)
    }
}
