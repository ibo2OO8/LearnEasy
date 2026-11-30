package com.ibrohimapk3.learneasy.domain.usecase.streak

import com.ibrohimapk3.learneasy.domain.entity.StreakModel
import com.ibrohimapk3.learneasy.domain.repository.StreakRepository
import java.time.LocalDate

/** Возвращает серию для показа. Если пропущен хотя бы один день, серия сгорела (0). */
class GetStreakUseCase(private val streakRepository: StreakRepository) {

    suspend operator fun invoke(today: LocalDate = LocalDate.now()): StreakModel {
        val progress = streakRepository.getProgress()
        val last = progress.lastDate ?: return StreakModel(days = 0, playedToday = false)

        return when (last) {
            // Сегодня уже занимался
            today -> StreakModel(days = progress.count, playedToday = true)
            // Занимался вчера: серия жива, ждём сегодняшнего занятия
            today.minusDays(1) -> StreakModel(days = progress.count, playedToday = false)
            // Был перерыв дольше дня: серия сгорела
            else -> StreakModel(days = 0, playedToday = false)
        }
    }
}
