package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.domain.repository.NameRepository

class NameRepositoryImpl(private val appPreferences: AppPreferences) : NameRepository {
    override suspend fun getName(): String? {
        return appPreferences.getName()
    }

    override suspend fun saveName(name: String) {
        appPreferences.saveName(name)
    }
}
