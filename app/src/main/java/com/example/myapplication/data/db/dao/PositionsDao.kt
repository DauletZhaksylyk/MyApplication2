package com.example.myapplication.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entities.PositionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PositionsDao {

    @Query("SELECT * FROM positions WHERE userId = :userId")
    fun observeByUser(userId: Long): Flow<List<PositionEntity>>

    @Query("SELECT * FROM positions WHERE userId = :userId AND ticker = :ticker LIMIT 1")
    suspend fun getByUserAndTicker(userId: Long, ticker: String): PositionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(p: PositionEntity)

    @Query("DELETE FROM positions WHERE userId = :userId AND ticker = :ticker")
    suspend fun delete(userId: Long, ticker: String)

    @Query("DELETE FROM positions WHERE userId = :userId")
    suspend fun deleteByUser(userId: Long)
}
