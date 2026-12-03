package com.ibrohimapk3.learneasy.domain.srs

import com.ibrohimapk3.learneasy.domain.entity.Grade
import com.ibrohimapk3.learneasy.domain.entity.ReviewCard
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Упрощённый алгоритм SM-2: по карточке и оценке считает новый интервал и дату показа.
 *
 * Чистая функция без Android-зависимостей, поэтому покрывается обычными unit-тестами.
 */
object Sm2Scheduler {

    const val MIN_EASE = 1.3

    private const val AGAIN_EASE_DELTA = -0.2
    private const val HARD_EASE_DELTA = -0.15
    private const val EASY_EASE_DELTA = 0.15

    private const val HARD_INTERVAL_FACTOR = 1.2
    private const val EASY_BONUS = 1.3

    /**
     * Возвращает карточку после ответа.
     *
     * @param today сегодняшний день в epoch day
     */
    fun review(card: ReviewCard, grade: Grade, today: Long): ReviewCard {
        return when (grade) {
            Grade.AGAIN -> card.copy(
                easeFactor = max(MIN_EASE, card.easeFactor + AGAIN_EASE_DELTA),
                intervalDays = 1,
                repetitions = 0,
                dueDay = today + 1,
            )

            Grade.HARD -> {
                val interval = max(1, (card.intervalDays * HARD_INTERVAL_FACTOR).roundToInt())
                card.copy(
                    easeFactor = max(MIN_EASE, card.easeFactor + HARD_EASE_DELTA),
                    intervalDays = interval,
                    repetitions = card.repetitions + 1,
                    dueDay = today + interval,
                )
            }

            Grade.GOOD -> {
                val interval = nextGoodInterval(card)
                card.copy(
                    intervalDays = interval,
                    repetitions = card.repetitions + 1,
                    dueDay = today + interval,
                )
            }

            Grade.EASY -> {
                val base = nextGoodInterval(card)
                // Минимум на один день дальше обычного «Хорошо», чтобы бонус всегда был заметен.
                val interval = max((base * EASY_BONUS).roundToInt(), base + 1)
                card.copy(
                    easeFactor = card.easeFactor + EASY_EASE_DELTA,
                    intervalDays = interval,
                    repetitions = card.repetitions + 1,
                    dueDay = today + interval,
                )
            }
        }
    }

    /** Сколько дней пройдёт до следующего показа, если поставить эту оценку. Нужно для подписей на кнопках. */
    fun previewIntervalDays(card: ReviewCard, grade: Grade): Int {
        return review(card, grade, today = 0L).intervalDays
    }

    private fun nextGoodInterval(card: ReviewCard): Int {
        return when (card.repetitions) {
            0 -> 1
            1 -> 3
            else -> max(1, (card.intervalDays * card.easeFactor).roundToInt())
        }
    }
}
