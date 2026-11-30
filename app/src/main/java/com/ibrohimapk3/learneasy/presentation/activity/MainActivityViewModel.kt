package com.ibrohimapk3.learneasy.presentation.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.AppLanguage
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.IsCompletedUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.GetLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.SaveLanguageUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainActivityViewModel(
    private val isCompletedUseCase: IsCompletedUseCase,
    private val getLanguageUseCase: GetLanguageUseCase,
    private val saveLanguageUseCase: SaveLanguageUseCase,
) : ViewModel() {
    private val _isCompleted = MutableStateFlow(false)
    val isCompleted: StateFlow<Boolean> = _isCompleted.asStateFlow()

    // Язык интерфейса. null = пользователь ещё не выбирал.
    private val _language = MutableStateFlow<AppLanguage?>(null)
    val language: StateFlow<AppLanguage?> = _language.asStateFlow()

    // false, пока не прочитаны сохранённые настройки: до этого экраны не показываем,
    // иначе на долю секунды мелькает выбор языка.
    private val _isReady = MutableStateFlow(false)
    val isReady: StateFlow<Boolean> = _isReady.asStateFlow()

    init {
        viewModelScope.launch {
            _isCompleted.value = isCompletedUseCase()
            _language.value = AppLanguage.fromCode(getLanguageUseCase.getLanguage())
            _isReady.value = true
        }
    }

    fun changeLanguage(language: AppLanguage) {
        viewModelScope.launch {
            saveLanguageUseCase.saveLanguage(language.code)
            _language.value = language
        }
    }
}
