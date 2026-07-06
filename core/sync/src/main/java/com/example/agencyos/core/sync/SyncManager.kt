package com.example.agencyos.core.sync

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

sealed interface SyncState {
    data object Idle : SyncState
    data object Syncing : SyncState
    data object Success : SyncState
    data class Error(val errorMessage: String, val exception: Throwable? = null) : SyncState
}

enum class ConflictResolutionStrategy {
    KEEP_LOCAL,
    KEEP_CLOUD,
    MERGE
}

interface SyncManager {
    val syncState: Flow<SyncState>
    suspend fun triggerSync(): Boolean
    suspend fun resolveConflict(conflictId: String, strategy: ConflictResolutionStrategy)
}

@Singleton
class OfflineSyncManager @Inject constructor() : SyncManager {
    private val _syncState = MutableStateFlow<SyncState>(SyncState.Idle)
    override val syncState: Flow<SyncState> = _syncState.asStateFlow()

    override suspend fun triggerSync(): Boolean {
        // Core functionality is fully offline; cloud-sync returns success directly
        return true
    }

    override suspend fun resolveConflict(conflictId: String, strategy: ConflictResolutionStrategy) {
        // No conflicts to resolve locally
    }
}
