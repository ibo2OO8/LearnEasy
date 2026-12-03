package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.ReviewDirection

interface ReviewSettingsRepository {
    /** Сколько карточек в одной сессии: просроченные и новые вместе. Действует сразу, без дневных ограничений. */
    suspend fun getSessionSize(): Int
    suspend fun saveSessionSize(size: Int)

    suspend fun getDirection(): ReviewDirection
    suspend fun saveDirection(direction: ReviewDirection)
}
