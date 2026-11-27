package com.ibrohimapk3.learneasy.presentation.screen.language.viewmodel

import androidx.lifecycle.ViewModel
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.SaveLanguageUseCase

class LanguageViewModel(
    private val saveLanguageUseCase: SaveLanguageUseCase,
) : ViewModel() {

    fun saveLanguage(language: AppLanguage) {
        saveLanguageUseCase.saveLanguage(language.code)
    }
}
