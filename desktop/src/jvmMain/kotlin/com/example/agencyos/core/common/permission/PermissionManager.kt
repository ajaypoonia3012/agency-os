package com.example.agencyos.core.common.permission

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PermissionManager {
    private val _permissionStates = MutableStateFlow<Map<String, PermissionState>>(emptyMap())
    val permissionStates: StateFlow<Map<String, PermissionState>> = _permissionStates.asStateFlow()

    fun checkPermission(permission: String): PermissionState {
        return PermissionState.Granted
    }

    fun updatePermissionState(permission: String, state: PermissionState) {}
}
