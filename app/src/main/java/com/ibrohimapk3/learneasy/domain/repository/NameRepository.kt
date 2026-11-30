package com.ibrohimapk3.learneasy.domain.repository

interface NameRepository {
    suspend fun getName(): String?

    suspend fun saveName(name: String)
}
