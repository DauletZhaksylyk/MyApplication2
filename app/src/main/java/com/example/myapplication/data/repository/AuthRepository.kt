package com.example.myapplication.data.repository

import com.example.myapplication.data.db.dao.SessionDao
import com.example.myapplication.data.db.dao.UserDao
import com.example.myapplication.data.db.entities.SessionEntity
import com.example.myapplication.data.db.entities.UserEntity
import com.example.myapplication.security.PasswordHasher
import com.example.myapplication.security.TotpManager

sealed class LoginResult {
    data class Success(val userId: Long) : LoginResult()
    data class RequiresTwoFactor(val userId: Long) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

data class TwoFactorSetupData(
    val secret: String,
    val otpAuthUrl: String
)

class AuthRepository(
    private val userDao: UserDao,
    private val sessionDao: SessionDao
) {
    suspend fun register(login: String, password: CharArray): Result<Long> {
        val existing = userDao.findByLogin(login)
        if (existing != null) return Result.failure(IllegalArgumentException("Логин уже занят"))
        if (login.any { it.isWhitespace() })
            return Result.failure(IllegalArgumentException("Логин не может содержать пробельные символы"))
        if (password.any { it.isWhitespace() })
            return Result.failure(IllegalArgumentException("Пароль не может содержать пробельные символы"))

        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash(password, salt)

        val id = userDao.insert(
            UserEntity(
                login = login,
                salt = salt,
                passwordHash = hash,
                balance = 0.0,
                isAdmin = false,
                twoFactorEnabled = false,
                totpSecret = null,
                pendingTotpSecret = null
            )
        )
        return Result.success(id)
    }

    suspend fun login(login: String, password: CharArray): LoginResult {
        val user = userDao.findByLogin(login)
            ?: return LoginResult.Error("Неверный логин или пароль")

        val ok = PasswordHasher.verify(password, user.salt, user.passwordHash)
        if (!ok) return LoginResult.Error("Неверный логин или пароль")

        return if (user.twoFactorEnabled) {
            LoginResult.RequiresTwoFactor(user.id)
        } else {
            sessionDao.upsert(SessionEntity(currentUserId = user.id))
            LoginResult.Success(user.id)
        }
    }

    suspend fun verifyTwoFactorAndOpenSession(userId: Long, code: String): Result<Unit> {
        val user = userDao.findById(userId)
            ?: return Result.failure(IllegalArgumentException("Пользователь не найден"))

        if (!user.twoFactorEnabled) {
            return Result.failure(IllegalStateException("Для пользователя не включена 2FA"))
        }

        val secret = user.totpSecret
            ?: return Result.failure(IllegalStateException("Отсутствует секрет 2FA"))

        val ok = TotpManager.verifyCode(secret, code)
        if (!ok) return Result.failure(IllegalArgumentException("Неверный код подтверждения"))

        sessionDao.upsert(SessionEntity(currentUserId = user.id))
        return Result.success(Unit)
    }

    suspend fun beginTwoFactorSetup(userId: Long, issuer: String = "MarketWise Invest"): Result<TwoFactorSetupData> {
        val user = userDao.findById(userId)
            ?: return Result.failure(IllegalArgumentException("Пользователь не найден"))

        val secret = TotpManager.generateSecret()
        userDao.savePendingTotpSecret(userId, secret)

        val url = TotpManager.buildOtpAuthUrl(
            issuer = issuer,
            accountName = user.login,
            secret = secret
        )

        return Result.success(
            TwoFactorSetupData(
                secret = secret,
                otpAuthUrl = url
            )
        )
    }

    suspend fun confirmTwoFactorSetup(userId: Long, code: String): Result<Unit> {
        val user = userDao.findById(userId)
            ?: return Result.failure(IllegalArgumentException("Пользователь не найден"))

        val pendingSecret = user.pendingTotpSecret
            ?: return Result.failure(IllegalStateException("Сначала начни настройку 2FA"))

        val ok = TotpManager.verifyCode(pendingSecret, code)
        if (!ok) return Result.failure(IllegalArgumentException("Неверный код подтверждения"))

        userDao.enableTwoFactor(userId, pendingSecret)
        return Result.success(Unit)
    }

    suspend fun disableTwoFactor(userId: Long, code: String): Result<Unit> {
        val user = userDao.findById(userId)
            ?: return Result.failure(IllegalArgumentException("Пользователь не найден"))

        val secret = user.totpSecret
            ?: return Result.failure(IllegalStateException("2FA не настроена"))

        val ok = TotpManager.verifyCode(secret, code)
        if (!ok) return Result.failure(IllegalArgumentException("Неверный код подтверждения"))

        userDao.disableTwoFactor(userId)
        return Result.success(Unit)
    }

    suspend fun logout() {
        sessionDao.upsert(SessionEntity(currentUserId = null))
    }

    suspend fun topUp(amount: Double): Result<Unit> {
        if (amount <= 0.0) return Result.failure(IllegalArgumentException("Сумма должна быть больше 0"))

        val session = sessionDao.get() ?: return Result.failure(IllegalStateException("Нет активной сессии"))
        val uid = session.currentUserId ?: return Result.failure(IllegalStateException("Нет активной сессии"))

        userDao.addToBalance(uid, amount)
        return Result.success(Unit)
    }

    fun observeUser(userId: Long) = userDao.observeById(userId)
}
