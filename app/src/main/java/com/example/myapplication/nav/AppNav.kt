package com.example.myapplication.nav

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myapplication.App
import com.example.myapplication.data.repository.AdminRepository
import com.example.myapplication.data.repository.AuthRepository
import com.example.myapplication.data.repository.MarketRepository
import com.example.myapplication.data.repository.PortfolioRepository
import com.example.myapplication.ui.screens.AdminScreen
import com.example.myapplication.ui.screens.DetailsScreen
import com.example.myapplication.ui.screens.HomeScreen
import com.example.myapplication.ui.screens.LoginScreen
import com.example.myapplication.ui.screens.RegisterScreen
import com.example.myapplication.ui.screens.TopUpScreen
import com.example.myapplication.ui.screens.TwoFactorScreen
import com.example.myapplication.ui.screens.TwoFactorSetupScreen
import com.example.myapplication.vm.AppViewModel
import com.example.myapplication.vm.AppViewModelFactory

@Composable
fun AppNav() {
    val context = LocalContext.current
    val app = context.applicationContext as App
    val db = app.db

    val authRepo = AuthRepository(db.userDao(), db.sessionDao())
    val marketRepo = MarketRepository(db.stocksDao())
    val portfolioRepo = PortfolioRepository(db.positionsDao())
    val adminRepo = AdminRepository(db.userDao(), db.positionsDao(), db.sessionDao())

    val vm: AppViewModel = viewModel(
        factory = AppViewModelFactory(
            authRepo = authRepo,
            sessionDao = db.sessionDao(),
            marketRepo = marketRepo,
            portfolioRepo = portfolioRepo,
            adminRepo = adminRepo
        )
    )

    val nav = rememberNavController()
    val start = if (vm.isAuthed) Routes.HOME else Routes.LOGIN

    NavHost(navController = nav, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                vm = vm,
                onSuccess = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onRegister = { nav.navigate(Routes.REGISTER) },
                onTwoFactorRequired = { userId ->
                    nav.navigate(Routes.twoFactor(userId))
                }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = vm,
                onBackToLogin = { nav.popBackStack() },
                onSuccess = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.TWO_FACTOR,
            arguments = listOf(navArgument("userId") { type = NavType.LongType })
        ) { backStackEntry ->
            val userId = backStackEntry.arguments?.getLong("userId") ?: 0L

            TwoFactorScreen(
                vm = vm,
                userId = userId,
                onSuccess = {
                    nav.navigate(Routes.HOME) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAILS,
            arguments = listOf(navArgument("ticker") { type = NavType.StringType })
        ) { backStackEntry ->
            val ticker = backStackEntry.arguments?.getString("ticker").orEmpty()
            DetailsScreen(vm = vm, ticker = ticker, onBack = { nav.popBackStack() })
        }

        composable(Routes.TOP_UP) {
            TopUpScreen(vm = vm, onBack = { nav.popBackStack() })
        }

        composable(Routes.TWO_FACTOR_SETUP) {
            TwoFactorSetupScreen(
                vm = vm,
                onBack = { nav.popBackStack() },
                onEnabled = { nav.popBackStack() }
            )
        }

        composable(Routes.ADMIN) {
            AdminScreen(
                vm = vm,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                vm = vm,
                onOpenDetails = { nav.navigate(Routes.details(it)) },
                onTopUp = { nav.navigate(Routes.TOP_UP) },
                onLogout = {
                    vm.logout()
                    nav.navigate(Routes.LOGIN) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onSetupTwoFactor = {
                    nav.navigate(Routes.TWO_FACTOR_SETUP)
                },
                onOpenAdmin = {
                    nav.navigate(Routes.ADMIN)
                }
            )
        }
    }
}
