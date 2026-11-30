package com.ibrohimapk3.learneasy.domain.repository

interface OnBoardingRepository {
    suspend fun isCompleted(): Boolean
    suspend fun complete()
}
