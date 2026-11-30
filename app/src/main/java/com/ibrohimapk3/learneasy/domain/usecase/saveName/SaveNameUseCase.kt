package com.ibrohimapk3.learneasy.domain.usecase.saveName

import com.ibrohimapk3.learneasy.domain.repository.NameRepository

class SaveNameUseCase(private val nameRepository: NameRepository) {
    suspend fun saveName(name: String) {
        nameRepository.saveName(name.trim())
    }
}
