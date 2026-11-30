package com.ibrohimapk3.learneasy.domain.repository

import kotlinx.coroutines.flow.Flow

interface FavoritesRepository {
    val favoriteWordKeys: Flow<Set<String>>
    suspend fun toggleFavorite(wordKey: String)
}