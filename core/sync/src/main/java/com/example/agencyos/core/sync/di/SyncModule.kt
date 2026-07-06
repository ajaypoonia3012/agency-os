package com.example.agencyos.core.sync.di

import com.example.agencyos.core.sync.OfflineSyncManager
import com.example.agencyos.core.sync.SyncManager
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class SyncModule {

    @Binds
    @Singleton
    abstract fun bindSyncManager(
        syncManager: OfflineSyncManager
    ): SyncManager
}
