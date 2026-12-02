package com.ibrohimapk3.learneasy.data.database

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface ReviewCardDao {

    @Query("SELECT * FROM review_cards")
    suspend fun getAll(): List<ReviewCardEntity>

    @Upsert
    suspend fun upsert(card: ReviewCardEntity)
}
