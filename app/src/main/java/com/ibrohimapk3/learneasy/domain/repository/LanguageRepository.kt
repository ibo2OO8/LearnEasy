package com.ibrohimapk3.learneasy.domain.repository

interface LanguageRepository {
    suspend fun getLanguage(): String?

    suspend fun saveLanguage(code: String)
}
