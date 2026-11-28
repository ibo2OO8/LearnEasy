package com.ibrohimapk3.learneasy.presentation.activity

import androidx.lifecycle.ViewModel
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.IsCompletedUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.GetLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.SaveLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivityViewModel(
    private val isCompletedUseCase: IsCompletedUseCase,
    private val getLanguageUseCase: GetLanguageUseCase,
    private val saveLanguageUseCase: SaveLanguageUseCase,
) : ViewModel() {
    private val _isCompleted = MutableStateFlow(false)
    var isCompleted = _isCompleted.asStateFlow()

    // Язык интерфейса. null = пользователь ещё не выбирал.
    private val _language = MutableStateFlow(AppLanguage.fromCode(getLanguageUseCase.getLanguage()))
    val language: StateFlow<AppLanguage?> = _language.asStateFlow()

    init {
        isCompleted()
    }

    private fun isCompleted() {
        _isCompleted.value = isCompletedUseCase.invoke()
    }

    /** Сохраняет язык и сразу применяет его: интерфейс перерисуется без перезапуска. */
    fun changeLanguage(language: AppLanguage) {
        saveLanguageUseCase.saveLanguage(language.code)
        _language.value = language
    }
}
