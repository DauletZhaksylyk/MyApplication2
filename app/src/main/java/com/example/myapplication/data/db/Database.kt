package com.example.myapplication.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.myapplication.data.db.dao.*
import com.example.myapplication.data.db.entities.*

@Database(
    entities = [
        UserEntity::class,
        StockEntity::class,
        StockHistoryEntity::class,
        PositionEntity::class,
        SessionEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun stocksDao(): StocksDao
    abstract fun positionsDao(): PositionsDao
    abstract fun sessionDao(): SessionDao
}
