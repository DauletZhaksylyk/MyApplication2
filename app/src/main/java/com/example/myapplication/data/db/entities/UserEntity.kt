package com.example.myapplication.data.db.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["login"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val login: String,
    val salt: ByteArray,
    val passwordHash: ByteArray,
    val balance: Double = 0.0,
    val isAdmin: Boolean = false,

    // 2FA
    val twoFactorEnabled: Boolean = false,
    val totpSecret: String? = null,
    val pendingTotpSecret: String? = null
)
