package com.ibrohimapk3.learneasy.presentation.activity

import androidx.lifecycle.ViewModel
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.IsCompletedUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.GetLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MainActivityViewModel(
    private val isCompletedUseCase: IsCompletedUseCase,
    private val getLanguageUseCase: GetLanguageUseCase,
) : ViewModel() {
    private val _isCompleted = MutableStateFlow(false)
    var isCompleted = _isCompleted.asStateFlow()

    init {
        isCompleted()
    }

    private fun isCompleted() {
        _isCompleted.value = isCompletedUseCase.invoke()
    }

    /** true, если пользователь уже выбирал язык интерфейса. */
    fun isLanguageChosen(): Boolean {
        return getLanguageUseCase.getLanguage() != null
    }
}
