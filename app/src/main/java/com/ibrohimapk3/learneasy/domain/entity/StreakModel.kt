package com.ibrohimapk3.learneasy.domain.entity

/** Серия для показа на экране. */
data class StreakModel(
    val days: Int,            // сколько дней подряд занимается пользователь
    val playedToday: Boolean, // сегодняшний день уже засчитан
)
