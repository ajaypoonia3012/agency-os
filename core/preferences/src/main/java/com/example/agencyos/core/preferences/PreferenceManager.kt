package com.example.agencyos.core.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "agency_os_settings")

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferenceRepository {

    private val dataStore = context.dataStore

    override val sessionUserId: Flow<Long?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            val id = preferences[PreferenceKeys.SESSION_USER_ID]
            if (id == null || id == -1L) null else id
        }

    override suspend fun setSessionUserId(userId: Long?) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.SESSION_USER_ID] = userId ?: -1L
        }
    }

    override val activeCompanyId: Flow<Long?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            val id = preferences[PreferenceKeys.ACTIVE_COMPANY_ID]
            if (id == null || id == -1L) null else id
        }

    override suspend fun setActiveCompanyId(companyId: Long?) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.ACTIVE_COMPANY_ID] = companyId ?: -1L
        }
    }

    override val darkModeEnabled: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.DARK_MODE_ENABLED] ?: false
        }

    override suspend fun setDarkModeEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.DARK_MODE_ENABLED] = enabled
        }
    }

    override val languageLocale: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.LANGUAGE_LOCALE] ?: "en"
        }

    override suspend fun setLanguageLocale(locale: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.LANGUAGE_LOCALE] = locale
        }
    }

    override val biometricsEnabled: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.BIOMETRICS_ENABLED] ?: false
        }

    override suspend fun setBiometricsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.BIOMETRICS_ENABLED] = enabled
        }
    }

    override val pinHash: Flow<String?> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.PIN_HASH]
        }

    override suspend fun setPinHash(hash: String?) {
        dataStore.edit { preferences ->
            if (hash == null) {
                preferences.remove(PreferenceKeys.PIN_HASH)
            } else {
                preferences[PreferenceKeys.PIN_HASH] = hash
            }
        }
    }

    override val passcodeEnabled: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.PASSCODE_ENABLED] ?: false
        }

    override suspend fun setPasscodeEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.PASSCODE_ENABLED] = enabled
        }
    }

    override val mockPrinterEnabled: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.MOCK_PRINTER_ENABLED] ?: false
        }

    override suspend fun setMockPrinterEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.MOCK_PRINTER_ENABLED] = enabled
        }
    }

    override val currency: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.CURRENCY] ?: "INR"
        }

    override suspend fun setCurrency(value: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.CURRENCY] = value
        }
    }

    override val dateFormat: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.DATE_FORMAT] ?: "dd/MM/yyyy"
        }

    override suspend fun setDateFormat(value: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.DATE_FORMAT] = value
        }
    }

    override val invoicePrefix: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.INVOICE_PREFIX] ?: "INV-"
        }

    override suspend fun setInvoicePrefix(value: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.INVOICE_PREFIX] = value
        }
    }

    override val invoiceTaxRate: Flow<String> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.INVOICE_TAX_RATE] ?: "18.0"
        }

    override suspend fun setInvoiceTaxRate(value: String) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.INVOICE_TAX_RATE] = value
        }
    }

    override val notifyTasks: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.NOTIFY_TASKS] ?: true
        }

    override suspend fun setNotifyTasks(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.NOTIFY_TASKS] = enabled
        }
    }

    override val notifyPayments: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.NOTIFY_PAYMENTS] ?: true
        }

    override suspend fun setNotifyPayments(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.NOTIFY_PAYMENTS] = enabled
        }
    }

    override val notifyFollowups: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.NOTIFY_FOLLOWUPS] ?: true
        }

    override suspend fun setNotifyFollowups(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.NOTIFY_FOLLOWUPS] = enabled
        }
    }

    override val notifyRenewals: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }.map { preferences ->
            preferences[PreferenceKeys.NOTIFY_RENEWALS] ?: true
        }

    override suspend fun setNotifyRenewals(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.NOTIFY_RENEWALS] = enabled
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { preferences ->
            preferences.remove(PreferenceKeys.SESSION_USER_ID)
        }
    }
}
