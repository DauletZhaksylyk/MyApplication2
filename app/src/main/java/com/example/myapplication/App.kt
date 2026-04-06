package com.example.myapplication

import android.app.Application
import androidx.room.Room
import com.example.myapplication.data.FakeRepository
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entities.SessionEntity
import com.example.myapplication.data.db.entities.StockEntity
import com.example.myapplication.data.db.entities.StockHistoryEntity
import com.example.myapplication.data.db.entities.UserEntity
import com.example.myapplication.security.PasswordHasher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App : Application() {
    lateinit var db: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "app.db"
        )
            .fallbackToDestructiveMigration()
            .build()

        CoroutineScope(Dispatchers.IO).launch {
            db.sessionDao().upsert(SessionEntity(id = 1, currentUserId = null))

            seedAdminUser()
            seedStocks()
        }
    }

    private suspend fun seedAdminUser() {
        val existingAdmin = db.userDao().findByLogin(DEFAULT_ADMIN_LOGIN)
        if (existingAdmin != null) return

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash(DEFAULT_ADMIN_PASSWORD.toCharArray(), salt)

        db.userDao().insert(
            UserEntity(
                login = DEFAULT_ADMIN_LOGIN,
                salt = salt,
                passwordHash = hash,
                balance = 0.0,
                isAdmin = true
            )
        )
    }

    private suspend fun seedStocks() {
        val count = db.stocksDao().countStocks()
        if (count != 0) return

        val stocks = FakeRepository.stocks.map {
            StockEntity(it.ticker, it.name, it.price, it.changePct)
        }
        db.stocksDao().upsertStocks(stocks)

        val history = FakeRepository.stocks.flatMap { stock ->
            stock.history.mapIndexed { index, price ->
                StockHistoryEntity(ticker = stock.ticker, idx = index, price = price)
            }
        }
        db.stocksDao().upsertHistory(history)
    }

    companion object {
        const val DEFAULT_ADMIN_LOGIN = "admin"
        const val DEFAULT_ADMIN_PASSWORD = "Admin12345"
    }
}
