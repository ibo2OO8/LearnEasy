package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository

class GetReviewQueueUseCase(
    private val repository: ReviewRepository,
    private val settings: ReviewSettingsRepository,
) {
    /** Очередь на сегодня. Новых слов не больше того, что осталось от дневного лимита. */
    suspend operator fun invoke(favoriteKeys: Set<String>, today: Long): List<ReviewCard> {
        val newLimit = (settings.getDailyNewLimit() - settings.getIntroducedToday(today)).coerceAtLeast(0)
        return repository.getQueue(favoriteKeys, today, newLimit)
    }
}
