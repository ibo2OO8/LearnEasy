package com.ibrohimapk3.learneasy.domain.usecase.profile

import com.ibrohimapk3.learneasy.domain.repository.ProfilePhotoRepository

class SaveProfilePhotoUseCase(private val repository: ProfilePhotoRepository) {
    suspend operator fun invoke(uri: String?) = repository.savePhotoUri(uri)
}
