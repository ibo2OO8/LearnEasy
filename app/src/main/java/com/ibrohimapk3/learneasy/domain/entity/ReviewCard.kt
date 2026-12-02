package com.ibrohimapk3.learneasy.domain.entity

/**
 * Состояние одного слова в системе интервального повторения.
 *
 * @property wordKey ключ слова, тот же, что и в избранном (например, "A2:17")
 * @property easeFactor коэффициент лёгкости, влияет на рост интервала
 * @property intervalDays текущий интервал в днях
 * @property repetitions сколько раз подряд слово вспомнили (сбрасывается на «Снова»)
 * @property dueDay дата следующего показа в виде epoch day (дни от 1970-01-01)
 */
data class ReviewCard(
    val wordKey: String,
    val easeFactor: Double = DEFAULT_EASE,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
    val dueDay: Long = 0L,
) {
    companion object {
        const val DEFAULT_EASE = 2.5
    }
}

/** Оценка, которую пользователь ставит после переворота карточки. */
enum class Grade { AGAIN, HARD, GOOD, EASY }
