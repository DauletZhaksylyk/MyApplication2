package com.example.myapplication.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entities.StockEntity
import com.example.myapplication.data.db.entities.StockHistoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StocksDao {

    @Query("SELECT * FROM stocks")
    fun observeStocks(): Flow<List<StockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStocks(items: List<StockEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHistory(items: List<StockHistoryEntity>)

    @Query("SELECT * FROM stock_history WHERE ticker = :ticker ORDER BY idx")
    suspend fun getHistory(ticker: String): List<StockHistoryEntity>

    @Query("SELECT COUNT(*) FROM stocks")
    suspend fun countStocks(): Int
}