package com.ibrohimapk3.learneasy.data.preferences

import android.content.Context
import androidx.core.content.edit

class AppPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("app_preferences", Context.MODE_PRIVATE)
    fun isOnboardingCompleted(): Boolean {
        return prefs.getBoolean("onBoarding_completed", false)
    }

    fun completeOnboarding() {
        prefs.edit {
            putBoolean("onBoarding_completed", true).apply()
        }
    }

    fun saveLevel(level: String) {
        prefs.edit {
            putString("level", level).apply()
        }
    }

    fun getLevel(): String? {
        return prefs.getString("level", "a1")
    }

    fun saveName(name: String) {
        prefs.edit {
            putString("user_name", name)
        }
    }

    fun getName(): String? {
        return prefs.getString("user_name", null)
    }

    fun saveLanguage(code: String) {
        prefs.edit {
            putString("app_language", code)
        }
    }

    fun getLanguage(): String? {
        return prefs.getString("app_language", null)
    }

    fun saveStreak(count: Int, lastDate: String) {
        prefs.edit {
            putInt("streak_count", count)
            putString("streak_last_date", lastDate)
        }
    }

    fun getStreakCount(): Int {
        return prefs.getInt("streak_count", 0)
    }

    fun getStreakLastDate(): String? {
        return prefs.getString("streak_last_date", null)
    }
}