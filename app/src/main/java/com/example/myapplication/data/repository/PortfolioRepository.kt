package com.example.myapplication.data.repository

import com.example.myapplication.data.Position
import com.example.myapplication.data.db.dao.PositionsDao
import com.example.myapplication.data.db.entities.PositionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PortfolioRepository(
    private val dao: PositionsDao
) {
    fun observePositions(userId: Long): Flow<Map<String, Position>> =
        dao.observeByUser(userId).map { list ->
            list.associate { e ->
                e.ticker to Position(e.ticker, e.avgPrice, e.shares)
            }
        }

    suspend fun buy(userId: Long, ticker: String, buyPrice: Double, shares: Int) {
        val current = dao.getByUserAndTicker(userId, ticker)
        val next = if (current == null) {
            PositionEntity(userId, ticker, avgPrice = buyPrice, shares = shares)
        } else {
            val totalShares = current.shares + shares
            val newAvg = ((current.avgPrice * current.shares) + (buyPrice * shares)) / totalShares
            current.copy(avgPrice = newAvg, shares = totalShares)
        }
        dao.upsert(next)
    }

    suspend fun sell(userId: Long, ticker: String, shares: Int) {
        val current = dao.getByUserAndTicker(userId, ticker) ?: return
        val remaining = current.shares - shares
        if (remaining <= 0) dao.delete(userId, ticker)
        else dao.upsert(current.copy(shares = remaining))
    }
}