package com.ibrohimapk3.learneasy.domain.usecase.profile

import com.ibrohimapk3.learneasy.domain.repository.ProfilePhotoRepository

class GetProfilePhotoUseCase(private val repository: ProfilePhotoRepository) {
    suspend operator fun invoke(): String? = repository.getPhotoUri()
}
