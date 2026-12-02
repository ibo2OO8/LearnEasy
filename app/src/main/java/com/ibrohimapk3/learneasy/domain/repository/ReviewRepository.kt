package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard

interface ReviewRepository {

    /**
     * Очередь сессии: сначала просроченные карточки (от самых старых), затем новые слова из избранного.
     * Всего не больше [sessionSize]. Карточки из избранного, которые уже удалили, в очередь не попадают,
     * но их прогресс сохраняется.
     */
    suspend fun getQueue(favoriteKeys: Set<String>, today: Long, sessionSize: Int): List<ReviewCard>

    suspend fun save(card: ReviewCard)
}
