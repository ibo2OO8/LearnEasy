package com.ibrohimapk3.learneasy.domain.repository

import kotlinx.coroutines.flow.Flow

interface LanguageRepository {
    suspend fun getLanguage(): String?

    /** Поток кода языка: обновляется при каждом сохранении языка. */
    fun observeLanguage(): Flow<String?>

    suspend fun saveLanguage(code: String)
}
