package com.example.agencyos.features.vault.di

import com.example.agencyos.core.common.printing.PlatformPrinter
import com.example.agencyos.features.vault.data.printing.AndroidPlatformPrinter
import com.example.agencyos.features.vault.data.repository.VaultRepositoryImpl
import com.example.agencyos.features.vault.domain.repository.VaultRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class VaultModule {

    @Binds
    @Singleton
    abstract fun bindVaultRepository(
        impl: VaultRepositoryImpl
    ): VaultRepository

    @Binds
    @Singleton
    abstract fun bindPlatformPrinter(
        printer: AndroidPlatformPrinter
    ): PlatformPrinter
}
