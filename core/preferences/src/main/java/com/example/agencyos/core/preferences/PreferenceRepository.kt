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

    val currency: Flow<String>
    suspend fun setCurrency(value: String)

    val dateFormat: Flow<String>
    suspend fun setDateFormat(value: String)

    val invoicePrefix: Flow<String>
    suspend fun setInvoicePrefix(value: String)

    val invoiceTaxRate: Flow<String>
    suspend fun setInvoiceTaxRate(value: String)

    val notifyTasks: Flow<Boolean>
    suspend fun setNotifyTasks(enabled: Boolean)

    val notifyPayments: Flow<Boolean>
    suspend fun setNotifyPayments(enabled: Boolean)

    val notifyFollowups: Flow<Boolean>
    suspend fun setNotifyFollowups(enabled: Boolean)

    val notifyRenewals: Flow<Boolean>
    suspend fun setNotifyRenewals(enabled: Boolean)

    suspend fun clearSession()
}
