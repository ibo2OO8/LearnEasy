package com.ibrohimapk3.learneasy.domain.usecase.saveLanguage

import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository

class GetLanguageUseCase(private val languageRepository: LanguageRepository) {
    suspend fun getLanguage(): String? {
        return languageRepository.getLanguage()
    }
}
