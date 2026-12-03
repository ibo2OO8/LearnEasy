package com.ibrohimapk3.learneasy.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.srs.DEFAULT_SESSION_SIZE
import kotlinx.coroutines.flow.first

private val Context.reviewSettingsDataStore by preferencesDataStore(name = "review_settings")

class ReviewSettingsDataStore(context: Context) : ReviewSettingsRepository {
    private val dataStore = context.applicationContext.reviewSettingsDataStore

    override suspend fun getSessionSize(): Int =
        dataStore.data.first()[SESSION_SIZE] ?: DEFAULT_SESSION_SIZE

    override suspend fun saveSessionSize(size: Int) {
        dataStore.edit { it[SESSION_SIZE] = size }
    }

    override suspend fun getDirection(): ReviewDirection {
        val saved = dataStore.data.first()[DIRECTION]
        return runCatching { ReviewDirection.valueOf(saved.orEmpty()) }
            .getOrDefault(ReviewDirection.EN_TO_RU)
    }

    override suspend fun saveDirection(direction: ReviewDirection) {
        dataStore.edit { it[DIRECTION] = direction.name }
    }

    private companion object {
        // Ключ оставлен прежним, чтобы не потерять уже выбранное значение
        val SESSION_SIZE = intPreferencesKey("daily_new_limit")
        val DIRECTION = stringPreferencesKey("direction")
    }
}
