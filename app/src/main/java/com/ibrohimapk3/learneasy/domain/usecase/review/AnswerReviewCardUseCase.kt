package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository
import com.ibrohimapk3.learneasy.domain.srs.Sm2Scheduler

class AnswerReviewCardUseCase(private val repository: ReviewRepository) {

    /** Пересчитывает карточку по оценке, сохраняет и возвращает новое состояние. */
    suspend operator fun invoke(card: ReviewCard, grade: Grade, today: Long): ReviewCard {
        val updated = Sm2Scheduler.review(card, grade, today)
        repository.save(updated)
        return updated
    }
}
