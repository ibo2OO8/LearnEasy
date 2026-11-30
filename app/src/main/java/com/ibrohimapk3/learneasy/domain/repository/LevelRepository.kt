package com.ibrohimapk3.learneasy.domain.repository

interface LevelRepository {
    suspend fun getLevel(): String?

    suspend fun saveLevel(level: String)

}
