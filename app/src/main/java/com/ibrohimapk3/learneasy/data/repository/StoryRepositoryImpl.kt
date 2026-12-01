package com.ibrohimapk3.learneasy.data.repository

import android.content.Context
import com.ibrohimapk3.learneasy.R
import com.ibrohimapk3.learneasy.data.entity.StoryJsonModel
import com.ibrohimapk3.learneasy.data.mapper.toDomain
import com.ibrohimapk3.learneasy.domain.entity.StoryModel
import com.ibrohimapk3.learneasy.domain.repository.StoryRepository
import kotlinx.serialization.json.Json

class StoryRepositoryImpl(private val context: Context) : StoryRepository {
    fun loadItems(context: Context, level: String): List<StoryJsonModel> {
        val id = when (level.uppercase()) {
            "A1" -> R.raw.story_a1
            "A2" -> R.raw.story_a2
            "B1" -> R.raw.story_b1
            "B2" -> R.raw.story_b2
            else -> {
                R.raw.story_a1
            }
        }
        val text = context.resources.openRawResource(id).bufferedReader().use { it.readText() }
        return Json { ignoreUnknownKeys = true }.decodeFromString(text)
    }

    override fun getStory(id: Int, level: String): StoryModel {
        val list = loadItems(context, level)
        return list[id - 1].toDomain()
    }

    override fun getStoryList(level: String): List<StoryModel> {
        val list = loadItems(context, level).map { it.toDomain() }
        return list
    }

}