package com.github.slavikjunior.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.github.slavikjunior.database.entity.StationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StationDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(stations: List<StationEntity>)

    @Query("SELECT * FROM stations WHERE title LIKE '%' || :query || '%' ORDER BY title LIMIT 20")
    fun searchByTitle(query: String): Flow<List<StationEntity>>

    @Query("SELECT COUNT(*) FROM stations")
    suspend fun count(): Int
}
