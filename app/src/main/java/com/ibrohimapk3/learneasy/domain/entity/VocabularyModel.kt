package com.ibrohimapk3.learneasy.domain.entity

data class VocabularyModel(
    val id: Int,
    val english: String,
    val translation: String,
    var level: String,
    val example: String,
    val category: String = "",
    /** Перевод примера на язык интерфейса; пусто, если перевода нет. */
    val exampleTranslation: String = "",
)

/** Stable key for favorites: level + id, e.g. "A2:17". */
val VocabularyModel.favoriteKey: String
    get() = "${level.uppercase()}:$id"