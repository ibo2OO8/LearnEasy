package com.ibrohimapk3.learneasy.domain.usecase.saveLanguage

import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository

class SaveLanguageUseCase(private val languageRepository: LanguageRepository) {
    suspend fun saveLanguage(code: String) {
        languageRepository.saveLanguage(code)
    }
}
