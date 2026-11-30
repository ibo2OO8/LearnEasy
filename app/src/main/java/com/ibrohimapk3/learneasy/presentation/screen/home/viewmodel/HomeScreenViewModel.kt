package com.ibrohimapk3.learneasy.presentation.screen.home.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.usecase.onboarding.CompleteUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import com.ibrohimapk3.learneasy.domain.entity.StreakModel
import com.ibrohimapk3.learneasy.domain.usecase.streak.GetStreakUseCase

class HomeScreenViewModel(
    private val completedUseCase: CompleteUseCase,
    private val getLevelUseCase: GetLevelUseCase,
    private val getNameUseCase: GetNameUseCase,
    private val getStreakUseCase: GetStreakUseCase,
) : ViewModel() {

    private val _userName = MutableStateFlow<String?>(null)
    val userName: StateFlow<String?> = _userName.asStateFlow()

    // Серия дней подряд (экран создаётся заново при каждом заходе на главную, значение свежее)
    private val _streak = MutableStateFlow(StreakModel(days = 0, playedToday = false))
    val streak: StateFlow<StreakModel> = _streak.asStateFlow()

    // null = уровень ещё не загружен
    private val _level = MutableStateFlow<String?>(null)
    val level: StateFlow<String?> = _level.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            completedUseCase()
            _userName.value = getNameUseCase.getName()?.takeIf { it.isNotBlank() }
            _streak.value = getStreakUseCase()
        }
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
