package com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException
import kotlin.toString

class StoryItemViewModel(
    private val getStoryUseCase: GetStoryUseCase,
    private val getLevelUseCase: GetLevelUseCase
) : ViewModel() {
    private val _item = MutableStateFlow(StoryModel(0, "", "", ""))
    val item = _item.asStateFlow()

    fun loadItem(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val level = try {
                getLevelUseCase.getLevel() ?: "A1"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                "A1"
            }
            _item.value = getStoryUseCase(id, level)
        }
    }

}