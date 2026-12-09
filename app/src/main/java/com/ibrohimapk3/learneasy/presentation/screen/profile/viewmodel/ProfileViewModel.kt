package com.ibrohimapk3.learneasy.presentation.screen.profile.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.StreakModel
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import com.ibrohimapk3.learneasy.domain.usecase.profile.GetProfilePhotoUseCase
import com.ibrohimapk3.learneasy.domain.usecase.profile.SaveProfilePhotoUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveName.GetNameUseCase
import com.ibrohimapk3.learneasy.domain.usecase.streak.GetStreakUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = true,
    val name: String? = null,
    val level: String = "A1",
    val streakDays: Int = 0,
    val favoriteWords: Int = 0,
    val photoUri: String? = null,
)

class ProfileViewModel(
    private val getName: GetNameUseCase,
    private val getLevel: GetLevelUseCase,
    private val getStreak: GetStreakUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val getProfilePhoto: GetProfilePhotoUseCase,
    private val saveProfilePhoto: SaveProfilePhotoUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            val name = runCatching { getName.getName() }.getOrNull()
            val level = runCatching { getLevel.getLevel() }.getOrNull() ?: "A1"
            val streak = runCatching { getStreak() }.getOrDefault(StreakModel(0, false))
            val favoriteWords = runCatching { favoritesRepository.favoriteWordKeys.first().size }
                .getOrDefault(0)
            val photoUri = runCatching { getProfilePhoto() }.getOrNull()

            _uiState.value = ProfileUiState(
                isLoading = false,
                name = name,
                level = level,
                streakDays = streak.days,
                favoriteWords = favoriteWords,
                photoUri = photoUri,
            )
        }
    }

    fun onNameSaved(name: String) {
        _uiState.value = _uiState.value.copy(name = name.trim())
    }

    fun savePhoto(uri: String) {
        viewModelScope.launch(Dispatchers.IO) {
            saveProfilePhoto(uri)
            _uiState.value = _uiState.value.copy(photoUri = uri)
        }
    }
}
