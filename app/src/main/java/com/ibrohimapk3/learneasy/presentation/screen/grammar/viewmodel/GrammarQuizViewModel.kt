package com.ibrohimapk3.learneasy.presentation.screen.grammar.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.GrammarQuizQuestion
import com.ibrohimapk3.learneasy.domain.usecase.grammar.GetItemByIdUseCase
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GrammarQuizUiState(
    val title: String = "",
    val questions: List<GrammarQuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOption: String? = null,
    // Ответы пользователя по порядку: answers[i] относится к questions[i]
    val answers: List<String> = emptyList(),
    val isFinished: Boolean = false,
    val isLoading: Boolean = true,
) {
    val total: Int get() = questions.size

    val currentQuestion: GrammarQuizQuestion? get() = questions.getOrNull(currentIndex)

    val correctCount: Int
        get() = questions.indices.count { i -> answers.getOrNull(i) == questions[i].answer }

    /** Индексы вопросов, на которые дан неверный ответ */
    val mistakeIndices: List<Int>
        get() = questions.indices.filter { i -> answers.getOrNull(i) != questions[i].answer }

    val progress: Float
        get() = if (total == 0) 0f else currentIndex.toFloat() / total
}

class GrammarQuizViewModel(
    private val getItemByIdUseCase: GetItemByIdUseCase,
    private val getLevelUseCase: GetLevelUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(GrammarQuizUiState())
    val uiState: StateFlow<GrammarQuizUiState> = _uiState.asStateFlow()

    private var loadedId: Int? = null

    fun load(id: Int) {
        if (loadedId == id) return
        loadedId = id

        viewModelScope.launch(Dispatchers.IO) {
            val level = try {
                getLevelUseCase.getLevel()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            } ?: "A1"

            val item = try {
                getItemByIdUseCase(id, level)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }

            _uiState.value = GrammarQuizUiState(
                title = item?.title.orEmpty(),
                questions = item?.quiz.orEmpty(),
                isLoading = false,
            )
        }
    }

    fun selectOption(option: String) {
        val state = _uiState.value
        if (state.isFinished || state.currentQuestion == null) return
        _uiState.update { it.copy(selectedOption = option) }
    }

    fun next() {
        val state = _uiState.value
        val selected = state.selectedOption ?: return
        if (state.isFinished) return

        val nextIndex = state.currentIndex + 1
        _uiState.update {
            it.copy(
                answers = it.answers + selected,
                currentIndex = nextIndex,
                selectedOption = null,
                isFinished = nextIndex >= state.total,
            )
        }
    }

    fun restart() {
        _uiState.update {
            it.copy(
                currentIndex = 0,
                selectedOption = null,
                answers = emptyList(),
                isFinished = false,
            )
        }
    }
}
