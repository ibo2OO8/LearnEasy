package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.StoryModel

interface StoryRepository {
    fun getStory(id: Int, level: String): StoryModel

    fun getStoryList(level: String): List<StoryModel>
}