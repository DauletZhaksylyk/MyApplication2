package com.example.myapplication.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplication.data.db.dao.SessionDao
import com.example.myapplication.data.repository.AdminRepository
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.MarketRepository
import com.example.myapplication.data.repository.PortfolioRepository

class AppViewModelFactory(
    private val authRepo: AuthRepository,
    private val sessionDao: SessionDao,
    private val marketRepo: MarketRepository,
    private val portfolioRepo: PortfolioRepository,
    private val adminRepo: AdminRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AppViewModel::class.java)) {
            return AppViewModel(authRepo, sessionDao, marketRepo, portfolioRepo, adminRepo) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
