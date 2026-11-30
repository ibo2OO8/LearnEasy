package com.ibrohimapk3.learneasy.domain.repository

import com.ibrohimapk3.learneasy.domain.entity.StreakProgress
import java.time.LocalDate

interface StreakRepository {
    suspend fun getProgress(): StreakProgress

    suspend fun changeProgress(count: Int, lastDate: LocalDate)
}
