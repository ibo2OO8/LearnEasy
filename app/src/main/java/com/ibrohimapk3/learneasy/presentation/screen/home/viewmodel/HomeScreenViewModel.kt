package com.ibrohimapk3.learneasy.presentation.screen.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.CompleteUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

class HomeScreenViewModel(
    private val completedUseCase: CompleteUseCase,
    private val getLevelUseCase: GetLevelUseCase,
) : ViewModel() {

    // null = уровень ещё не загружен
    private val _level = MutableStateFlow<String?>(null)
    val level: StateFlow<String?> = _level.asStateFlow()

    private fun complete() {
        completedUseCase.invoke()
    }

    init {
        complete()
        loadLevel()
    }

    private fun loadLevel() {
        viewModelScope.launch(Dispatchers.IO) {
            _level.value = try {
                getLevelUseCase.getLevel() ?: "A1"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "A1"
            }
        }
    }
}