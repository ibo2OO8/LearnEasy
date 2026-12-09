package com.ibrohimapk3.learneasy.data.repository

import com.ibrohimapk3.learneasy.data.preferences.AppPreferences
import com.ibrohimapk3.learneasy.domain.repository.ProfilePhotoRepository

class ProfilePhotoRepositoryImpl(
    private val preferences: AppPreferences,
) : ProfilePhotoRepository {
    override suspend fun getPhotoUri(): String? = preferences.getProfilePhotoUri()

    override suspend fun savePhotoUri(uri: String?) {
        preferences.saveProfilePhotoUri(uri)
    }
}
