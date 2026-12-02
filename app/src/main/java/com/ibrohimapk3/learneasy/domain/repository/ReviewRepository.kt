package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard

interface ReviewRepository {

    /**
     * Очередь на сегодня: сначала просроченные карточки (от самых старых), затем новые слова из избранного.
     * Новых не больше [newLimit]. Карточки из избранного, которые уже удалили, в очередь не попадают,
     * но их прогресс сохраняется.
     */
    suspend fun getQueue(favoriteKeys: Set<String>, today: Long, newLimit: Int): List<ReviewCard>

    /** Все карточки избранных слов, включая ещё не начатые, без фильтра по дате. */
    suspend fun getAll(favoriteKeys: Set<String>): List<ReviewCard>

    suspend fun save(card: ReviewCard)
}
