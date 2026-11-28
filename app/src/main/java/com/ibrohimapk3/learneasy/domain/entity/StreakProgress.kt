package com.ibrohimapk3.learneasy.domain.entity

import java.time.LocalDate

/** То, что хранится на диске: длина серии и дата последнего засчитанного дня. */
data class StreakProgress(
    val count: Int,
    val lastDate: LocalDate?,
)
