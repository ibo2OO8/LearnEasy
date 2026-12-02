package com.ibrohimapk3.learneasy.domain.usecase.review

import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import com.ibrohimapk3.learneasy.domain.repository.ReviewRepository
import com.ibrohimapk3.learneasy.domain.repository.ReviewSettingsRepository
import com.ibrohimapk3.learneasy.domain.srs.Sm2Scheduler

class AnswerReviewCardUseCase(
    private val repository: ReviewRepository,
    private val settings: ReviewSettingsRepository,
) {

    /** Пересчитывает карточку по оценке, сохраняет и возвращает новое состояние. */
    suspend operator fun invoke(card: ReviewCard, grade: Grade, today: Long): ReviewCard {
        // Новое слово ещё ни разу не отвечали: dueDay == 0 и повторов нет
        val isNew = card.repetitions == 0 && card.dueDay == 0L
        val updated = Sm2Scheduler.review(card, grade, today)
        repository.save(updated)
        if (isNew) settings.incrementIntroducedToday(today)
        return updated
    }
}
