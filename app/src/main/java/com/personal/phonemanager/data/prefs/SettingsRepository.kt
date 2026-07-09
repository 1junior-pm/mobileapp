package com.personal.phonemanager.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** User-facing settings backed by DataStore. */
data class Settings(
    val consentAccepted: Boolean = false,
    val autoRecordCalls: Boolean = false,
    val autoDeleteDays: Int = 0 // 0 = never auto-delete
)

class SettingsRepository(private val context: Context) {

    private object Keys {
        val CONSENT = booleanPreferencesKey("consent_accepted")
        val AUTO_RECORD = booleanPreferencesKey("auto_record_calls")
        val AUTO_DELETE_DAYS = intPreferencesKey("auto_delete_days")
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            consentAccepted = p[Keys.CONSENT] ?: false,
            autoRecordCalls = p[Keys.AUTO_RECORD] ?: false,
            autoDeleteDays = p[Keys.AUTO_DELETE_DAYS] ?: 0
        )
    }

    suspend fun setConsentAccepted(value: Boolean) =
        edit { it[Keys.CONSENT] = value }

    suspend fun setAutoRecordCalls(value: Boolean) =
        edit { it[Keys.AUTO_RECORD] = value }

    suspend fun setAutoDeleteDays(days: Int) =
        edit { it[Keys.AUTO_DELETE_DAYS] = days }

    private suspend fun edit(
        block: suspend (androidx.datastore.preferences.core.MutablePreferences) -> Unit
    ) {
        context.dataStore.edit(block)
    }
}
