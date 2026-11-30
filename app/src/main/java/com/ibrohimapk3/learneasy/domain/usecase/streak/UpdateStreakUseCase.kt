package com.ibrohimapk3.learneasy.domain.usecase.streak

import com.ibrohimapk3.learneasy.domain.repository.StreakRepository
import java.time.LocalDate

/** Засчитывает сегодняшний день в серию. Вызывать, когда пользователь позанимался. */
class UpdateStreakUseCase(private val streakRepository: StreakRepository) {

    suspend operator fun invoke(today: LocalDate = LocalDate.now()) {
        val progress = streakRepository.getProgress()

        val newCount = when (progress.lastDate) {
            // Сегодня уже засчитано, повторно не прибавляем
            today -> return
            // Занимался вчера: серия продолжается
            today.minusDays(1) -> progress.count + 1
            // Первое занятие или был перерыв: начинаем серию заново
            else -> 1
        }
        streakRepository.changeProgress(newCount, today)
    }
}
