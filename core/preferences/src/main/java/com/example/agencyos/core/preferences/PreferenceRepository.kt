package com.example.agencyos.core.preferences

import kotlinx.coroutines.flow.Flow

interface PreferenceRepository {
    val sessionUserId: Flow<Long?>
    suspend fun setSessionUserId(userId: Long?)

    val activeCompanyId: Flow<Long?>
    suspend fun setActiveCompanyId(companyId: Long?)

    val darkModeEnabled: Flow<Boolean>
    suspend fun setDarkModeEnabled(enabled: Boolean)

    val languageLocale: Flow<String>
    suspend fun setLanguageLocale(locale: String)

    val biometricsEnabled: Flow<Boolean>
    suspend fun setBiometricsEnabled(enabled: Boolean)

    val pinHash: Flow<String?>
    suspend fun setPinHash(hash: String?)

    val passcodeEnabled: Flow<Boolean>
    suspend fun setPasscodeEnabled(enabled: Boolean)

    val mockPrinterEnabled: Flow<Boolean>
    suspend fun setMockPrinterEnabled(enabled: Boolean)

    suspend fun clearSession()
}
