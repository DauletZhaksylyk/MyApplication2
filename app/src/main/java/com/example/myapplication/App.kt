package com.example.myapplication

import android.app.Application
import androidx.room.Room
import com.example.myapplication.data.FakeRepository
import com.example.myapplication.data.db.AppDatabase
import com.example.myapplication.data.db.entities.StockEntity
import com.example.myapplication.data.db.entities.StockHistoryEntity
import com.example.myapplication.data.db.entities.SessionEntity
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
        ).build()

        // seed в фоне
        CoroutineScope(Dispatchers.IO).launch {
            // session строка (чтобы observe не был null)
            db.sessionDao().upsert(SessionEntity(id = 1, currentUserId = null))

            val count = db.stocksDao().countStocks()
            if (count == 0) {
                val stocks = FakeRepository.stocks.map {
                    StockEntity(it.ticker, it.name, it.price, it.changePct)
                }
                db.stocksDao().upsertStocks(stocks)

                val history = FakeRepository.stocks.flatMap { s ->
                    s.history.mapIndexed { idx, price ->
                        StockHistoryEntity(ticker = s.ticker, idx = idx, price = price)
                    }
                }
                db.stocksDao().upsertHistory(history)
            }
        }
    }
}