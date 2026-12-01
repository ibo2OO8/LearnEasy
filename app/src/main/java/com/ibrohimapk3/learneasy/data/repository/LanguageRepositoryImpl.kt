package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository
import kotlinx.coroutines.flow.Flow

class LanguageRepositoryImpl(private val appPreferences: AppPreferences) : LanguageRepository {
    override suspend fun getLanguage(): String? {
        return appPreferences.getLanguage()
    }

    override fun observeLanguage(): Flow<String?> {
        return appPreferences.observeLanguage()
    }

    override suspend fun saveLanguage(code: String) {
        appPreferences.saveLanguage(code)
    }
}
