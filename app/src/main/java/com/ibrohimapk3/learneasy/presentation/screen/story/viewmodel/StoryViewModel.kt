package com.ibrohimapk3.learneasy.presentation.screen.story.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.usecase.saveLevel.GetLevelUseCase
import com.ibrohimapk3.learneasy.domain.usecase.story.GetStoryListUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class StoryViewModel(
    private val getStoryListUseCase: GetStoryListUseCase,
    private var getLevelUseCase: GetLevelUseCase
) : ViewModel() {
    private val _storyList = MutableStateFlow<List<StoryModel>>(emptyList())

    var storyList: StateFlow<List<StoryModel>> = _storyList.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch(Dispatchers.IO) {
            var level: String? = "A1"
            try {
                level = getLevelUseCase.getLevel()
            } catch (e: Exception) {
            }
            _storyList.value = getStoryListUseCase.invoke(level = level.toString())
        }
    }

}