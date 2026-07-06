package com.example.agencyos.di

import android.content.Context
import com.example.agencyos.BuildConfig
import com.example.agencyos.core.common.permission.PermissionManager
import com.example.agencyos.core.common.version.BuildInfo
import com.example.agencyos.core.common.version.DefaultMigrationManager
import com.example.agencyos.core.common.version.MigrationManager
import com.example.agencyos.core.common.version.VersionManager
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds
    @Singleton
    abstract fun bindMigrationManager(
        defaultMigrationManager: DefaultMigrationManager
    ): MigrationManager

    companion object {

        @Provides
        @Singleton
        fun provideBuildInfo(): BuildInfo {
            return BuildInfo(
                versionCode = BuildConfig.VERSION_CODE,
                versionName = BuildConfig.VERSION_NAME,
                isDebug = BuildConfig.DEBUG
            )
        }

        @Provides
        @Singleton
        fun providePermissionManager(
            @ApplicationContext context: Context
        ): PermissionManager {
            return PermissionManager(context)
        }
    }
}
