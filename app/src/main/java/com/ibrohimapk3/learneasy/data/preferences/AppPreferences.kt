package com.ibrohimapk3.learneasy.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private const val PREFERENCES_NAME = "app_preferences"

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = PREFERENCES_NAME,
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, PREFERENCES_NAME))
    },
)

class AppPreferences(context: Context) {
    private val dataStore = context.applicationContext.appPreferencesDataStore

    suspend fun isOnboardingCompleted(): Boolean =
        dataStore.data.first()[ONBOARDING_COMPLETED] ?: false

    suspend fun completeOnboarding() {
        dataStore.edit { it[ONBOARDING_COMPLETED] = true }
    }

    suspend fun saveLevel(level: String) {
        dataStore.edit { it[LEVEL] = level }
    }

    suspend fun getLevel(): String = dataStore.data.first()[LEVEL] ?: "A1"

    suspend fun saveName(name: String) {
        dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun getName(): String? = dataStore.data.first()[USER_NAME]

    suspend fun saveProfilePhotoUri(uri: String?) {
        dataStore.edit {
            if (uri == null) it.remove(PROFILE_PHOTO_URI) else it[PROFILE_PHOTO_URI] = uri
        }
    }

    suspend fun getProfilePhotoUri(): String? = dataStore.data.first()[PROFILE_PHOTO_URI]

    suspend fun saveLanguage(code: String) {
        dataStore.edit { it[APP_LANGUAGE] = code }
    }

    suspend fun getLanguage(): String? = dataStore.data.first()[APP_LANGUAGE]

    /** Поток языка: эмитит новое значение при каждом сохранении. */
    fun observeLanguage(): Flow<String?> = dataStore.data.map { it[APP_LANGUAGE] }

    suspend fun saveStreak(count: Int, lastDate: String) {
        dataStore.edit {
            it[STREAK_COUNT] = count
            it[STREAK_LAST_DATE] = lastDate
        }
    }

    suspend fun getStreakCount(): Int = dataStore.data.first()[STREAK_COUNT] ?: 0

    suspend fun getStreakLastDate(): String? = dataStore.data.first()[STREAK_LAST_DATE]

    private companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onBoarding_completed")
        val LEVEL = stringPreferencesKey("level")
        val USER_NAME = stringPreferencesKey("user_name")
        val PROFILE_PHOTO_URI = stringPreferencesKey("profile_photo_uri")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val STREAK_LAST_DATE = stringPreferencesKey("streak_last_date")
    }
}
