package com.example.agencyos.core.common.permission

import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor(
    private val context: Context
) {
    private val _permissionStates = MutableStateFlow<Map<String, PermissionState>>(emptyMap())
    val permissionStates: StateFlow<Map<String, PermissionState>> = _permissionStates.asStateFlow()

    fun checkPermission(permission: String): PermissionState {
        val status = ContextCompat.checkSelfPermission(context, permission)
        val state = if (status == PackageManager.PERMISSION_GRANTED) {
            PermissionState.Granted
        } else {
            PermissionState.Denied
        }
        
        val updatedMap = _permissionStates.value.toMutableMap().apply {
            put(permission, state)
        }
        _permissionStates.value = updatedMap
        return state
    }

    fun updatePermissionState(permission: String, state: PermissionState) {
        val updatedMap = _permissionStates.value.toMutableMap().apply {
            put(permission, state)
        }
        _permissionStates.value = updatedMap
    }
}
