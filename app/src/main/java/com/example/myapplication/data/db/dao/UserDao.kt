package com.example.myapplication.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.db.entities.UserEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE login = :login LIMIT 1")
    suspend fun findByLogin(login: String): UserEntity?

    @Query("UPDATE users SET balance = balance + :amount WHERE id = :userId")
    suspend fun addToBalance(userId: Long, amount: Double)

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    suspend fun findById(userId: Long): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeById(userId: Long): Flow<UserEntity?>

    // ===== 2FA =====

    @Query("""
        UPDATE users
        SET pendingTotpSecret = :secret
        WHERE id = :userId
    """)
    suspend fun savePendingTotpSecret(userId: Long, secret: String?)

    @Query("""
        UPDATE users
        SET twoFactorEnabled = 1,
            totpSecret = :secret,
            pendingTotpSecret = NULL
        WHERE id = :userId
    """)
    suspend fun enableTwoFactor(userId: Long, secret: String)

    @Query("""
        UPDATE users
        SET twoFactorEnabled = 0,
            totpSecret = NULL,
            pendingTotpSecret = NULL
        WHERE id = :userId
    """)
    suspend fun disableTwoFactor(userId: Long)
}