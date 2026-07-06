package com.example.agencyos.core.common.permission

sealed interface PermissionState {
    data object Granted : PermissionState
    data object Denied : PermissionState
    data object ShowRationale : PermissionState
}
