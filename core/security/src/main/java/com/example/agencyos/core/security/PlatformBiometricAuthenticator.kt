package com.example.agencyos.core.security

import androidx.fragment.app.FragmentActivity

interface PlatformBiometricAuthenticator {
    fun isBiometricAuthAvailable(): Boolean
    fun authenticate(
        activity: FragmentActivity,
        title: String,
        subtitle: String,
        onSuccess: () -> Unit,
        onFailed: () -> Unit,
        onError: (errorCode: Int, errString: CharSequence) -> Unit
    )
}
