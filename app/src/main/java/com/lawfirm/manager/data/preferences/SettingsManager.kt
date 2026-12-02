package com.lawfirm.manager.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "law_firm_settings")

data class AppSettings(
    val officeName: String = "مكتب العدالة للمحاماة والاستشارات",
    val lawyerName: String = "الأستاذ المحامي",
    val darkMode: Boolean = false,
    val biometricEnabled: Boolean = false,
    val alarmHour: Int = 20, // 8:00 PM default
    val alarmMinute: Int = 0,
    val alarmVibrate: Boolean = true,
    val currencySymbol: String = "ر.س"
)

class SettingsManager(private val context: Context) {

    companion object {
        val KEY_OFFICE_NAME = stringPreferencesKey("office_name")
        val KEY_LAWYER_NAME = stringPreferencesKey("lawyer_name")
        val KEY_DARK_MODE = booleanPreferencesKey("dark_mode")
        val KEY_BIOMETRIC = booleanPreferencesKey("biometric_enabled")
        val KEY_ALARM_HOUR = intPreferencesKey("alarm_hour")
        val KEY_ALARM_MINUTE = intPreferencesKey("alarm_minute")
        val KEY_ALARM_VIBRATE = booleanPreferencesKey("alarm_vibrate")
        val KEY_CURRENCY = stringPreferencesKey("currency_symbol")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { prefs ->
        AppSettings(
            officeName = prefs[KEY_OFFICE_NAME] ?: "مكتب العدالة للمحاماة والاستشارات",
            lawyerName = prefs[KEY_LAWYER_NAME] ?: "الأستاذ المحامي",
            darkMode = prefs[KEY_DARK_MODE] ?: false,
            biometricEnabled = prefs[KEY_BIOMETRIC] ?: false,
            alarmHour = prefs[KEY_ALARM_HOUR] ?: 20,
            alarmMinute = prefs[KEY_ALARM_MINUTE] ?: 0,
            alarmVibrate = prefs[KEY_ALARM_VIBRATE] ?: true,
            currencySymbol = prefs[KEY_CURRENCY] ?: "ر.س"
        )
    }

    suspend fun updateOfficeInfo(officeName: String, lawyerName: String, currency: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_OFFICE_NAME] = officeName
            prefs[KEY_LAWYER_NAME] = lawyerName
            prefs[KEY_CURRENCY] = currency
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_BIOMETRIC] = enabled }
    }

    suspend fun setAlarmTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[KEY_ALARM_HOUR] = hour
            it[KEY_ALARM_MINUTE] = minute
        }
    }

    suspend fun setAlarmVibrate(enabled: Boolean) {
        context.dataStore.edit { it[KEY_ALARM_VIBRATE] = enabled }
    }
}
