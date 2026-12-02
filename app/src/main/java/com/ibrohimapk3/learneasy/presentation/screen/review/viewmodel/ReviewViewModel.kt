package com.ibrohimapk3.learneasy.presentation.screen.review.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection
import com.ibrohimapk3.learneasy.domain.entity.VocabularyModel
import com.ibrohimapk3.learneasy.domain.entity.favoriteKey
import com.ibrohimapk3.learneasy.domain.repository.FavoritesRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.repository.VocabularyRepository
import com.ibrohimapk3.learneasy.domain.usecase.review.AnswerReviewCardUseCase
import com.ibrohimapk3.learneasy.domain.usecase.review.GetPracticeQueueUseCase
import com.ibrohimapk3.learneasy.domain.usecase.review.GetReviewQueueUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate

/**
 * Вопрос в сессии: слово, четыре варианта ответа и правильный.
 * Направление задаёт, что является ответом: перевод или английское слово.
 */
data class ReviewItem(
    val card: ReviewCard,
    val word: VocabularyModel,
    val options: List<String>,
    val correctOption: String,
)

data class ReviewUiState(
    val isLoading: Boolean = true,
    val current: ReviewItem? = null,
    val direction: ReviewDirection = ReviewDirection.EN_TO_RU,
    val selectedOption: String? = null,
    /** Ответ уже проверен, показываем результат и кнопку «Дальше». */
    val isChecked: Boolean = false,
    val isCorrect: Boolean = false,
    /** Сколько слов в этой сессии. */
    val total: Int = 0,
    /** Сколько слов уже отвечены правильно. */
    val finished: Int = 0,
    val correct: Int = 0,
    val isSessionDone: Boolean = false,
    val hasFavorites: Boolean = false,
)

class ReviewViewModel(
    private val getReviewQueue: GetReviewQueueUseCase,
    private val answerReviewCard: AnswerReviewCardUseCase,
    private val getPracticeQueue: GetPracticeQueueUseCase,
    private val favoritesRepository: FavoritesRepository,
    private val vocabularyRepository: VocabularyRepository,
    private val settingsRepository: ReviewSettingsRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReviewUiState())
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val queue = ArrayDeque<ReviewItem>()

    /** В режиме практики расписание и счётчик новых слов не меняются. */
    private var isPractice = false

    /** Карточка после сохранения оценки, нужна для повторного показа при ошибке. */
    private var pendingCard: ReviewCard? = null
    private var isChecking = false

    init {
        load()
    }

    private fun load() {
        viewModelScope.launch {
            val favorites = favoritesRepository.favoriteWordKeys.first()
            val direction = settingsRepository.getDirection()
            val cards = getReviewQueue(favorites, today())
            isPractice = false
            startSession(
                items = toItems(cards, direction),
                hasFavorites = favorites.isNotEmpty(),
                direction = direction,
            )
        }
    }

    /** Дополнительная практика: все избранные слова, без расписания и лимита. */
    fun startPractice() {
        viewModelScope.launch {
            val favorites = favoritesRepository.favoriteWordKeys.first()
            val direction = settingsRepository.getDirection()
            val cards = getPracticeQueue(favorites).shuffled()
            isPractice = true
            startSession(
                items = toItems(cards, direction),
                hasFavorites = favorites.isNotEmpty(),
                direction = direction,
            )
        }
    }

    private fun startSession(items: List<ReviewItem>, hasFavorites: Boolean, direction: ReviewDirection) {
        queue.clear()
        queue.addAll(items)
        pendingCard = null
        _uiState.value = ReviewUiState(
            isLoading = false,
            current = queue.firstOrNull(),
            direction = direction,
            total = items.size,
            isSessionDone = items.isEmpty(),
            hasFavorites = hasFavorites,
        )
    }

    private suspend fun toItems(cards: List<ReviewCard>, direction: ReviewDirection): List<ReviewItem> {
        // Ключ вида "A2:17": нужный уровень берём из ключа
        val levelWords = cards
            .map { it.wordKey.substringBefore(':') }
            .distinct()
            .flatMap { vocabularyRepository.getAllItem(it) }
        val words = levelWords.associateBy { it.favoriteKey }

        return cards.mapNotNull { card ->
            val word = words[card.wordKey] ?: return@mapNotNull null
            val correct = answerOf(word, direction)
            // Неверные варианты берём из других слов того же набора, без повторов
            val distractors = levelWords
                .asSequence()
                .filter { it.favoriteKey != word.favoriteKey }
                .map { answerOf(it, direction) }
                .filter { it != correct }
                .distinct()
                .toList()
                .shuffled()
                .take(OPTIONS_COUNT - 1)

            ReviewItem(
                card = card,
                word = word,
                options = (distractors + correct).shuffled(),
                correctOption = correct,
            )
        }
    }

    fun select(option: String) {
        val state = _uiState.value
        if (state.isChecked) return
        _uiState.value = state.copy(selectedOption = option)
    }

    /** Проверяет выбранный вариант и сохраняет оценку: верно → «Хорошо», неверно → «Снова». */
    fun check() {
        val state = _uiState.value
        val item = queue.firstOrNull() ?: return
        val selected = state.selectedOption ?: return
        if (state.isChecked || isChecking) return

        val correct = selected == item.correctOption
        isChecking = true
        viewModelScope.launch {
            try {
                pendingCard = if (isPractice) {
                    item.card
                } else {
                    answerReviewCard(item.card, if (correct) Grade.GOOD else Grade.AGAIN, today())
                }
            } finally {
                isChecking = false
            }

            val now = _uiState.value
            _uiState.value = now.copy(
                isChecked = true,
                isCorrect = correct,
                finished = if (correct) now.finished + 1 else now.finished,
                correct = if (correct) now.correct + 1 else now.correct,
            )
        }
    }

    /** Переход к следующему слову. Неверно отвеченное возвращается в конец сессии. */
    fun next() {
        val state = _uiState.value
        if (!state.isChecked) return
        val item = queue.removeFirstOrNull() ?: return

        if (!state.isCorrect) queue.addLast(item.copy(card = pendingCard ?: item.card))
        pendingCard = null

        _uiState.value = state.copy(
            current = queue.firstOrNull(),
            selectedOption = null,
            isChecked = false,
            isCorrect = false,
            isSessionDone = queue.isEmpty(),
        )
    }

    private fun answerOf(word: VocabularyModel, direction: ReviewDirection): String =
        if (direction == ReviewDirection.EN_TO_RU) word.translation else word.english

    private fun today(): Long = LocalDate.now().toEpochDay()

    private companion object {
        const val OPTIONS_COUNT = 4
    }
}
