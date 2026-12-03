package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository

class GetReviewQueueUseCase(
    private val repository: ReviewRepository,
    private val settings: ReviewSettingsRepository,
) {
    /** Очередь сессии: не больше выбранного в настройках количества карточек. */
    suspend operator fun invoke(favoriteKeys: Set<String>, today: Long): List<ReviewCard> =
        repository.getQueue(favoriteKeys, today, settings.getSessionSize())
}
