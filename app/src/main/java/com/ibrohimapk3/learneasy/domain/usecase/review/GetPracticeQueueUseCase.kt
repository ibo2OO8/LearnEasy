package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository

class GetPracticeQueueUseCase(private val repository: ReviewRepository) {
    /** Все избранные слова без учёта расписания и дневного лимита, для дополнительной практики. */
    suspend operator fun invoke(favoriteKeys: Set<String>): List<ReviewCard> =
        repository.getAll(favoriteKeys)
}
