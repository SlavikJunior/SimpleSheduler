package com.github.slavikjunior.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.github.slavikjunior.database.dao.StationDao
import com.github.slavikjunior.database.entity.StationEntity

@Database(entities = [StationEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun stationDao(): StationDao
}
