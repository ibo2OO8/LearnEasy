package com.ibrohimapk3.learneasy.domain.usecase.saveLanguage

import com.ibrohimapk3.learneasy.domain.repository.LanguageRepository
import kotlinx.coroutines.flow.Flow

class ObserveLanguageUseCase(private val languageRepository: LanguageRepository) {
    operator fun invoke(): Flow<String?> = languageRepository.observeLanguage()
}
