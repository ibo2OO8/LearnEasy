package com.ibrohimapk3.learneasy.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore by preferencesDataStore(name = "favorites")

class FavoritesDataStore(context: Context) : FavoritesRepository {
    private val dataStore = context.applicationContext.favoritesDataStore
    private val favoriteKeys = stringSetPreferencesKey("favorite_word_keys")

    override val favoriteWordKeys: Flow<Set<String>> = dataStore.data.map { preferences ->
        preferences[favoriteKeys].orEmpty()
    }

    override suspend fun toggleFavorite(wordKey: String) {
        dataStore.edit { preferences ->
            val updatedFavorites = preferences[favoriteKeys].orEmpty().toMutableSet()
            if (!updatedFavorites.add(wordKey)) updatedFavorites.remove(wordKey)
            preferences[favoriteKeys] = updatedFavorites
        }
    }
}
