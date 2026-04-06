package com.example.myapplication.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.myapplication.data.AdminUserSummary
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

    @Query(
        """
        SELECT
            users.id AS id,
            users.login AS login,
            users.balance AS balance,
            users.isAdmin AS isAdmin,
            users.twoFactorEnabled AS twoFactorEnabled,
            COUNT(positions.ticker) AS positionCount
        FROM users
        LEFT JOIN positions ON users.id = positions.userId
        GROUP BY users.id, users.login, users.balance, users.isAdmin, users.twoFactorEnabled
        ORDER BY users.isAdmin DESC, users.login ASC
        """
    )
    fun observeAdminUsers(): Flow<List<AdminUserSummary>>

    @Query("UPDATE users SET balance = :balance WHERE id = :userId")
    suspend fun setBalance(userId: Long, balance: Double)

    @Query("DELETE FROM users WHERE id = :userId")
    suspend fun deleteById(userId: Long)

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
