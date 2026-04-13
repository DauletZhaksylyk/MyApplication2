package com.example.myapplication.data.repository

import com.example.myapplication.data.db.dao.PositionsDao
import com.example.myapplication.data.db.dao.SessionDao
import com.example.myapplication.data.db.dao.UserDao
import com.example.myapplication.data.db.entities.SessionEntity
import kotlinx.coroutines.flow.Flow

class AdminRepository(
    private val userDao: UserDao,
    private val positionsDao: PositionsDao,
    private val sessionDao: SessionDao
) {
    fun observeUsers() = userDao.observeAdminUsers()

    suspend fun setUserBalance(adminUserId: Long, targetUserId: Long, balance: Double): Result<Unit> {
        val admin = userDao.findById(adminUserId)
            ?: return Result.failure(IllegalStateException("Admin session not found"))
        if (!admin.isAdmin) return Result.failure(IllegalAccessException("Access denied"))
        if (balance < 0.0) return Result.failure(IllegalArgumentException("Balance must be non-negative"))

        val target = userDao.findById(targetUserId)
            ?: return Result.failure(IllegalArgumentException("User not found"))
        if (target.isAdmin) return Result.failure(IllegalArgumentException("Admin balance cannot be edited here"))

        userDao.setBalance(targetUserId, balance)
        return Result.success(Unit)
    }

    suspend fun deleteUser(adminUserId: Long, targetUserId: Long): Result<Unit> {
        val admin = userDao.findById(adminUserId)
            ?: return Result.failure(IllegalStateException("Admin session not found"))
        if (!admin.isAdmin) return Result.failure(IllegalAccessException("Access denied"))

        val target = userDao.findById(targetUserId)
            ?: return Result.failure(IllegalArgumentException("User not found"))
        if (target.isAdmin) return Result.failure(IllegalArgumentException("Admin account cannot be deleted"))

        positionsDao.deleteByUser(targetUserId)
        userDao.deleteById(targetUserId)

        val session = sessionDao.get()
        if (session?.currentUserId == targetUserId) {
            sessionDao.upsert(SessionEntity(id = 1, currentUserId = null))
        }

        return Result.success(Unit)
    }
}
