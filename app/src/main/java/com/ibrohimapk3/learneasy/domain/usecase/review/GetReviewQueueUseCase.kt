package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository

class GetReviewQueueUseCase(private val repository: ReviewRepository) {
    suspend operator fun invoke(favoriteKeys: Set<String>, today: Long, newLimit: Int): List<ReviewCard> =
        repository.getQueue(favoriteKeys, today, newLimit)
}
