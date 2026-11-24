package com.ibrohimapk3.learneasy.data.entity

import kotlinx.serialization.Serializable

@Serializable
data class StoryJsonModel(
    val id: Int,
    val title: String,
    val level: String,
    val text: String,
)