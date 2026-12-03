package com.ibrohimapk3.learneasy.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ReviewCardEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reviewCardDao(): ReviewCardDao
}
