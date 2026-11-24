package com.ibrohimapk3.learneasy.domain.usecase.story

import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.repository.StoryRepository

class GetStoryUseCase(private val storyRepository: StoryRepository) {
    operator fun invoke(id: Int, level: String): StoryModel {
        return storyRepository.getStory(id, level)
    }
}