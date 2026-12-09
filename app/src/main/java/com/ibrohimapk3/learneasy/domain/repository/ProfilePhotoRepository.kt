package com.ibrohimapk3.learneasy.domain.repository

interface ProfilePhotoRepository {
    suspend fun getPhotoUri(): String?
    suspend fun savePhotoUri(uri: String?)
}
