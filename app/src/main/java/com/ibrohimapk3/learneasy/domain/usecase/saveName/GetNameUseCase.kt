package com.ibrohimapk3.learneasy.domain.usecase.saveName

import com.ibrohimapk3.learneasy.domain.repository.NameRepository

class GetNameUseCase(private val nameRepository: NameRepository) {
    suspend fun getName(): String? {
        return nameRepository.getName()
    }
}
