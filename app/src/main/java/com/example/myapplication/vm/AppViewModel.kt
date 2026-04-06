package com.example.myapplication.vm

import androidx.compose.runtime.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.Position
import com.example.myapplication.data.Stock
import com.example.myapplication.data.db.dao.SessionDao
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.LoginResult
import com.example.myapplication.data.repository.MarketRepository
import com.example.myapplication.data.repository.PortfolioRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val MIN_PASSWORD_LEN = 8

class AppViewModel(
    private val authRepo: AuthRepository,
    private val sessionDao: SessionDao,
    private val marketRepo: MarketRepository,
    private val portfolioRepo: PortfolioRepository
) : ViewModel() {

    var isAuthed by mutableStateOf(false)
        private set

    private var userJob: Job? = null

    var authError by mutableStateOf<String?>(null)
        private set

    var topUpError by mutableStateOf<String?>(null)
        private set

    var currentUserId by mutableStateOf<Long?>(null)
        private set

    var pendingTwoFactorUserId by mutableStateOf<Long?>(null)
        private set

    var cash by mutableStateOf(0.0)
        private set

    var positions by mutableStateOf<Map<String, Position>>(emptyMap())
        private set

    var market by mutableStateOf<List<Stock>>(emptyList())
        private set

    var pendingTotpSecret by mutableStateOf<String?>(null)
        private set

    var pendingOtpAuthUrl by mutableStateOf<String?>(null)
        private set

    private var positionsJob: Job? = null

    init {
        viewModelScope.launch {
            marketRepo.observeMarket().collectLatest { market = it }
        }

        viewModelScope.launch {
            sessionDao.observe().collectLatest { s ->
                currentUserId = s?.currentUserId
                isAuthed = currentUserId != null

                positionsJob?.cancel()
                userJob?.cancel()

                positions = emptyMap()
                cash = 0.0

                val uid = currentUserId
                if (uid != null) {
                    userJob = viewModelScope.launch {
                        authRepo.observeUser(uid).collectLatest { user ->
                            if (user != null) cash = user.balance
                        }
                    }

                    positionsJob = viewModelScope.launch {
                        portfolioRepo.observePositions(uid).collectLatest { positions = it }
                    }
                }
            }
        }
    }

    fun login(login: String, pass: String) {
        authError = null
        pendingTwoFactorUserId = null

        viewModelScope.launch {
            when (val res = authRepo.login(login, pass.toCharArray())) {
                is LoginResult.Success -> {
                    authError = null
                }
                is LoginResult.RequiresTwoFactor -> {
                    pendingTwoFactorUserId = res.userId
                }
                is LoginResult.Error -> {
                    authError = res.message
                }
            }
        }
    }

    fun verifyTwoFactor(userId: Long, code: String, onSuccess: () -> Unit) {
        authError = null
        viewModelScope.launch {
            val res = authRepo.verifyTwoFactorAndOpenSession(userId, code)
            val err = res.exceptionOrNull()?.message
            authError = err
            if (err == null) onSuccess()
        }
    }

    fun consumePendingTwoFactorNavigation() {
        pendingTwoFactorUserId = null
    }

    fun register(login: String, pass: String) {
        authError = null

        val l = login.trim()
        when {
            l.isEmpty() -> {
                authError = "Логин не должен быть пустым"
                return
            }
            pass.length < MIN_PASSWORD_LEN -> {
                authError = "Пароль должен быть минимум $MIN_PASSWORD_LEN символов"
                return
            }
        }

        viewModelScope.launch {
            val res = authRepo.register(l, pass.toCharArray())
            authError = res.exceptionOrNull()?.message
        }
    }

    fun logout() {
        authError = null
        pendingTwoFactorUserId = null
        viewModelScope.launch { authRepo.logout() }
    }

    fun buy(ticker: String, shares: Int) {
        val uid = currentUserId ?: return
        if (shares <= 0) return
        val stock = market.firstOrNull { it.ticker == ticker } ?: return
        val cost = stock.price * shares
        if (cost > cash) return

        cash -= cost

        viewModelScope.launch {
            portfolioRepo.buy(uid, ticker, buyPrice = stock.price, shares = shares)
        }
    }

    fun sell(ticker: String, shares: Int) {
        val uid = currentUserId ?: return
        if (shares <= 0) return
        val stock = market.firstOrNull { it.ticker == ticker } ?: return

        val current = positions[ticker] ?: return
        if (shares > current.shares) return

        val proceeds = stock.price * shares
        cash += proceeds

        viewModelScope.launch {
            portfolioRepo.sell(uid, ticker, shares)
        }
    }

    fun portfolioValue(): Double {
        val m = market.associateBy { it.ticker }
        val stocksValue = positions.values.sumOf { p -> (m[p.ticker]?.price ?: 0.0) * p.shares }
        return cash + stocksValue
    }

    fun unrealizedPnl(ticker: String): Double {
        val stock = market.firstOrNull { it.ticker == ticker } ?: return 0.0
        val pos = positions[ticker] ?: return 0.0
        return (stock.price - pos.avgPrice) * pos.shares
    }

    fun formatMoney(v: Double): String {
        val rounded = ((v * 100.0).roundToInt()) / 100.0
        return "$" + "%,.2f".format(rounded)
    }

    fun topUp(amountText: String, onSuccess: () -> Unit = {}) {
        topUpError = null

        val amount = amountText.replace(',', '.').toDoubleOrNull()
            ?: run {
                topUpError = "Введите корректную сумму"
                return
            }

        if (amount <= 0.0) {
            topUpError = "Сумма должна быть больше 0"
            return
        }

        viewModelScope.launch {
            val res = authRepo.topUp(amount)
            val err = res.exceptionOrNull()?.message
            topUpError = err
            if (err == null) onSuccess()
        }
    }

    fun beginTwoFactorSetup() {
        val uid = currentUserId ?: run {
            authError = "Нет активной сессии"
            return
        }

        authError = null
        viewModelScope.launch {
            val res = authRepo.beginTwoFactorSetup(uid)
            val data = res.getOrNull()
            authError = res.exceptionOrNull()?.message
            pendingTotpSecret = data?.secret
            pendingOtpAuthUrl = data?.otpAuthUrl
        }
    }

    fun confirmTwoFactorSetup(code: String, onSuccess: () -> Unit) {
        val uid = currentUserId ?: run {
            authError = "Нет активной сессии"
            return
        }

        authError = null
        viewModelScope.launch {
            val res = authRepo.confirmTwoFactorSetup(uid, code)
            val err = res.exceptionOrNull()?.message
            authError = err
            if (err == null) {
                pendingTotpSecret = null
                pendingOtpAuthUrl = null
                onSuccess()
            }
        }
    }
}