package com.ibrohimapk3.learneasy.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.srs.DEFAULT_NEW_CARDS_PER_DAY
import kotlinx.coroutines.flow.first

private val Context.reviewSettingsDataStore by preferencesDataStore(name = "review_settings")

class ReviewSettingsDataStore(context: Context) : ReviewSettingsRepository {
    private val dataStore = context.applicationContext.reviewSettingsDataStore

    override suspend fun getDailyNewLimit(): Int =
        dataStore.data.first()[DAILY_NEW_LIMIT] ?: DEFAULT_NEW_CARDS_PER_DAY

    override suspend fun saveDailyNewLimit(limit: Int) {
        dataStore.edit { it[DAILY_NEW_LIMIT] = limit }
    }

    override suspend fun getDirection(): ReviewDirection {
        val saved = dataStore.data.first()[DIRECTION]
        return runCatching { ReviewDirection.valueOf(saved.orEmpty()) }
            .getOrDefault(ReviewDirection.EN_TO_RU)
    }

    override suspend fun saveDirection(direction: ReviewDirection) {
        dataStore.edit { it[DIRECTION] = direction.name }
    }

    override suspend fun getIntroducedToday(today: Long): Int {
        val prefs = dataStore.data.first()
        return if (prefs[INTRODUCED_DAY] == today) prefs[INTRODUCED_COUNT] ?: 0 else 0
    }

    override suspend fun incrementIntroducedToday(today: Long) {
        dataStore.edit { prefs ->
            val current = if (prefs[INTRODUCED_DAY] == today) prefs[INTRODUCED_COUNT] ?: 0 else 0
            prefs[INTRODUCED_DAY] = today
            prefs[INTRODUCED_COUNT] = current + 1
        }
    }

    private companion object {
        val DAILY_NEW_LIMIT = intPreferencesKey("daily_new_limit")
        val DIRECTION = stringPreferencesKey("direction")
        val INTRODUCED_DAY = longPreferencesKey("introduced_day")
        val INTRODUCED_COUNT = intPreferencesKey("introduced_count")
    }
}
