package com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import com.ibrohimapk3.learneasy.domain.repository.VocabularyRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.usecase.review.AnswerReviewCardUseCase
import com.ibrohimapk3.learneasy.domain.usecase.review.GetReviewQueueUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Карточка с данными слова, которые нужны для показа. */
data class ReviewItem(val card: ReviewCard, val word: VocabularyModel)

data class ReviewUiState(
    val isLoading: Boolean = true,
    val current: ReviewItem? = null,
    val revealed: Boolean = false,
    /** Сколько слов в этой сессии (без учёта повторных показов после «Снова»). */
    val total: Int = 0,
    /** Сколько слов уже закрыто оценкой «Трудно», «Хорошо» или «Легко». */
    val finished: Int = 0,
    val correct: Int = 0,
    val isSessionDone: Boolean = false,
    val hasFavorites: Boolean = false,
    val direction: ReviewDirection = ReviewDirection.EN_TO_RU,
)

class ReviewViewModel(
    private val getReviewQueue: GetReviewQueueUseCase,
    private val answerReviewCard: AnswerReviewCardUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val vocabularyRepository: VocabularyRepository,
    private val settingsRepository: ReviewSettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val queue = ArrayDeque<ReviewItem>()

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val favorites = favoritesRepository.favoriteWordKeys.first()
            val cards = getReviewQueue(favorites, today())

            // Ключ вида "A2:17": нужный уровень берём из ключа и грузим слова только этих уровней
            val words = cards
                .map { it.wordKey.substringBefore(':') }
                .distinct()
                .flatMap { vocabularyRepository.getAllItem(it) }
                .associateBy { it.favoriteKey }

            val items = cards.mapNotNull { card ->
                words[card.wordKey]?.let { ReviewItem(card, it) }
            }

            queue.clear()
            queue.addAll(items)

            _uiState.value = ReviewUiState(
                isLoading = false,
                current = queue.firstOrNull(),
                total = items.size,
                isSessionDone = items.isEmpty(),
                hasFavorites = favorites.isNotEmpty(),
                direction = settingsRepository.getDirection(),
            )
        }
    }

    fun reveal() {
        _uiState.value = _uiState.value.copy(revealed = true)
    }

    fun answer(grade: Grade) {
        val item = queue.removeFirstOrNull() ?: return
        viewModelScope.launch {
            val updated = answerReviewCard(item.card, grade, today())
            // «Снова» возвращает карточку в конец этой же сессии, с новым состоянием
            if (grade == Grade.AGAIN) queue.addLast(item.copy(card = updated))

            val state = _uiState.value
            val isDone = grade != Grade.AGAIN
            val isCorrect = grade == Grade.GOOD || grade == Grade.EASY

            _uiState.value = state.copy(
                current = queue.firstOrNull(),
                revealed = false,
                finished = if (isDone) state.finished + 1 else state.finished,
                correct = if (isCorrect) state.correct + 1 else state.correct,
                isSessionDone = queue.isEmpty(),
            )
        }
    }

    private fun today(): Long = LocalDate.now().toEpochDay()

}
