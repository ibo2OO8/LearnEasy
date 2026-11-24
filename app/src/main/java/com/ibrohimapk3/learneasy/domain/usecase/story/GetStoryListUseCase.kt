package com.ibrohimapk3.learneasy.domain.usecase.story

import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.repository.StoryRepository

class GetStoryListUseCase(private val storyRepository: StoryRepository) {
    operator fun invoke(level: String): List<StoryModel> {
        return storyRepository.getStoryList(level)
    }
}