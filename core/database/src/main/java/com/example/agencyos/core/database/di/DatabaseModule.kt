package com.example.agencyos.core.database.di

import android.content.Context
import com.example.agencyos.core.database.AgencyOSDatabase
import com.example.agencyos.core.database.dao.AuditLogDao
import com.example.agencyos.core.database.dao.CompanyDao
import com.example.agencyos.core.database.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

import com.example.agencyos.core.database.dao.ClientDao

import com.example.agencyos.core.database.dao.ProjectDao

import com.example.agencyos.core.database.AndroidDatabaseFactory
import com.example.agencyos.core.database.PlatformDatabaseFactory

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun providePlatformDatabaseFactory(
        @ApplicationContext context: Context
    ): PlatformDatabaseFactory {
        return AndroidDatabaseFactory(context)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        factory: PlatformDatabaseFactory
    ): AgencyOSDatabase {
        return factory.createDatabase()
    }

    @Provides
    @Singleton
    fun provideCompanyDao(database: AgencyOSDatabase): CompanyDao {
        return database.companyDao()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: AgencyOSDatabase): UserDao {
        return database.userDao()
    }

    @Provides
    @Singleton
    fun provideAuditLogDao(database: AgencyOSDatabase): AuditLogDao {
        return database.auditLogDao()
    }

    @Provides
    @Singleton
    fun provideClientDao(database: AgencyOSDatabase): ClientDao {
        return database.clientDao()
    }

    @Provides
    @Singleton
    fun provideProjectDao(database: AgencyOSDatabase): ProjectDao {
        return database.projectDao()
    }

    @Provides
    @Singleton
    fun provideFinanceDao(database: AgencyOSDatabase): com.example.agencyos.core.database.dao.FinanceDao {
        return database.financeDao()
    }

    @Provides
    @Singleton
    fun provideCatalogDao(database: AgencyOSDatabase): com.example.agencyos.core.database.dao.CatalogDao {
        return database.catalogDao()
    }
}
