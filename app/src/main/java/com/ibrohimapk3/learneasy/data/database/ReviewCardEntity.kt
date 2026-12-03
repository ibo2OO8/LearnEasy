package com.ibrohimapk3.learneasy.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard

@Entity(tableName = "review_cards")
data class ReviewCardEntity(
    @PrimaryKey val wordKey: String,
    val easeFactor: Double,
    val intervalDays: Int,
    val repetitions: Int,
    val dueDay: Long,
) {
    fun toDomain() = ReviewCard(
        wordKey = wordKey,
        easeFactor = easeFactor,
        intervalDays = intervalDays,
        repetitions = repetitions,
        dueDay = dueDay,
    )
}

fun ReviewCard.toEntity() = ReviewCardEntity(
    wordKey = wordKey,
    easeFactor = easeFactor,
    intervalDays = intervalDays,
    repetitions = repetitions,
    dueDay = dueDay,
)
