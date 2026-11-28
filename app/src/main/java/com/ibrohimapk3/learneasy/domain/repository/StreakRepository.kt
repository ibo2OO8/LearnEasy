package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.StreakProgress
import java.time.LocalDate

interface StreakRepository {
    fun getProgress(): StreakProgress

    fun changeProgress(count: Int, lastDate: LocalDate)
}
