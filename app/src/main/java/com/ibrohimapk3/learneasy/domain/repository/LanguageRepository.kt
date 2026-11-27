package com.ibrohimapk3.learneasy.domain.repository

interface LanguageRepository {
    fun getLanguage(): String?

    fun saveLanguage(code: String)
}
