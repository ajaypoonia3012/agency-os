package com.example.agencyos.features.crm.di

import com.example.agencyos.features.crm.data.repository.CrmRepositoryImpl
import com.example.agencyos.features.crm.domain.repository.CrmRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class CrmModule {

    @Binds
    @Singleton
    abstract fun bindCrmRepository(
        crmRepositoryImpl: CrmRepositoryImpl
    ): CrmRepository
}
