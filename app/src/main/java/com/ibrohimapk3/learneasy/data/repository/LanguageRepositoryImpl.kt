package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository

class LanguageRepositoryImpl(private val appPreferences: AppPreferences) : LanguageRepository {
    override suspend fun getLanguage(): String? {
        return appPreferences.getLanguage()
    }

    override suspend fun saveLanguage(code: String) {
        appPreferences.saveLanguage(code)
    }
}
