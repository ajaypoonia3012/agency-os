package com.example.agencyos.core.preferences

import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey

object PreferenceKeys {
    val SESSION_USER_ID = longPreferencesKey("session_user_id")
    val ACTIVE_COMPANY_ID = longPreferencesKey("active_company_id")
    val DARK_MODE_ENABLED = booleanPreferencesKey("dark_mode_enabled")
    val LANGUAGE_LOCALE = stringPreferencesKey("language_locale")
    val BIOMETRICS_ENABLED = booleanPreferencesKey("biometrics_enabled")
    val PIN_HASH = stringPreferencesKey("pin_hash")
    val PASSCODE_ENABLED = booleanPreferencesKey("passcode_enabled")
    val MOCK_PRINTER_ENABLED = booleanPreferencesKey("mock_printer_enabled")
    val CURRENCY = stringPreferencesKey("currency")
    val DATE_FORMAT = stringPreferencesKey("date_format")
    val INVOICE_PREFIX = stringPreferencesKey("invoice_prefix")
    val INVOICE_TAX_RATE = stringPreferencesKey("invoice_tax_rate")
    val NOTIFY_TASKS = booleanPreferencesKey("notify_tasks")
    val NOTIFY_PAYMENTS = booleanPreferencesKey("notify_payments")
    val NOTIFY_FOLLOWUPS = booleanPreferencesKey("notify_followups")
    val NOTIFY_RENEWALS = booleanPreferencesKey("notify_renewals")
}
