package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.domain.entity.StreakProgress
import com.ibrohimapk3.learneasy.domain.repository.StreakRepository
import java.time.LocalDate

class StreakRepositoryImpl(private val appPreferences: AppPreferences) : StreakRepository {

    override suspend fun getProgress(): StreakProgress {
        // Дата хранится строкой вида 2026-11-28, из неё снова получаем LocalDate
        val lastDate = appPreferences.getStreakLastDate()?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        }
        return StreakProgress(count = appPreferences.getStreakCount(), lastDate = lastDate)
    }

    override suspend fun changeProgress(count: Int, lastDate: LocalDate) {
        appPreferences.saveStreak(count, lastDate.toString())
    }
}
