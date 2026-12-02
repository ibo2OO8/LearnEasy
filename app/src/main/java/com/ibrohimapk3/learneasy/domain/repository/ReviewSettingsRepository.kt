package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection

interface ReviewSettingsRepository {
    suspend fun getDailyNewLimit(): Int
    suspend fun saveDailyNewLimit(limit: Int)

    suspend fun getDirection(): ReviewDirection
    suspend fun saveDirection(direction: ReviewDirection)

    /** Сколько новых слов уже начато сегодня. Со сменой дня счётчик обнуляется. */
    suspend fun getIntroducedToday(today: Long): Int
    suspend fun incrementIntroducedToday(today: Long)
}
