package com.example.agencyos.core.common.version

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

interface MigrationManager {
    suspend fun checkAndRunMigrations(currentVersion: Int, targetVersion: Int)
}

@Singleton
class DefaultMigrationManager @Inject constructor() : MigrationManager {
    override suspend fun checkAndRunMigrations(currentVersion: Int, targetVersion: Int) {
        // Future migrations will be executed here based on version increments
    }
}

@Singleton
class VersionManager @Inject constructor(
    private val buildInfo: BuildInfo,
    private val migrationManager: MigrationManager
) {
    fun getBuildInfo(): BuildInfo = buildInfo

    fun getReleaseNotes(): Flow<List<ReleaseNotes>> = flow {
        emit(
            listOf(
                ReleaseNotes(
                    version = "1.0.0",
                    notes = listOf(
                        "Initial Alpha Release",
                        "Multi-user local login and role-based permissions",
                        "Dynamic company branding engine configuration"
                    )
                )
            )
        )
    }

    suspend fun initializeAppVersion(installedVersion: Int) {
        val target = buildInfo.versionCode
        if (installedVersion < target) {
            migrationManager.checkAndRunMigrations(installedVersion, target)
        }
    }
}
