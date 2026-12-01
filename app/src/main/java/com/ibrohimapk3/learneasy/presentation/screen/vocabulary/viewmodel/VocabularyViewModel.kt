package com.ibrohimapk3.learneasy.presentation.screen.vocabulary.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import com.ibrohimapk3.learneasy.domain.usecase.saveLanguage.ObserveLanguageUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.vocabulary.GetAllIVocabularyUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.cancellation.CancellationException

class VocabularyViewModel(
    private val getAllIVocabularyUseCase: GetAllIVocabularyUseCase,
    private val getLevelUseCase: GetLevelUseCase,
    private val observeLanguageUseCase: ObserveLanguageUseCase,
    private val favoritesRepository: FavoritesRepository,
) : ViewModel() {

    private val _vocabularyList = MutableStateFlow<List<VocabularyModel>>(emptyList())
    val vocabularyList: StateFlow<List<VocabularyModel>> = _vocabularyList.asStateFlow()

    private val _level = MutableStateFlow("A1")
    val level: StateFlow<String> = _level.asStateFlow()

    val favoriteWordKeys: StateFlow<Set<String>> = favoritesRepository.favoriteWordKeys.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptySet(),
    )

    init {
        // Список грузится при старте и заново при каждой смене языка — без перезапуска экрана
        viewModelScope.launch {
            observeLanguageUseCase()
                .distinctUntilChanged()
                .collectLatest { loadData() }
        }
    }

    private suspend fun loadData() {
        val loadedLevel = withContext(Dispatchers.IO) {
            try {
                getLevelUseCase.getLevel() ?: "A1"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "A1"
            }
        }
        _level.value = loadedLevel
        _vocabularyList.value = withContext(Dispatchers.IO) {
            getAllIVocabularyUseCase(loadedLevel)
        }
    }

    fun toggleFavorite(word: VocabularyModel) {
        viewModelScope.launch {
            favoritesRepository.toggleFavorite(word.favoriteKey)
        }
    }
}
