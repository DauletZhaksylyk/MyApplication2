package com.example.myapplication.nav

object Routes {
    const val LOGIN = "login"
    const val HOME = "home"
    const val DETAILS = "details/{ticker}"
    const val REGISTER = "register"
    const val TOP_UP = "top_up"
    const val TWO_FACTOR = "two_factor/{userId}"
    const val TWO_FACTOR_SETUP = "two_factor_setup"

    fun twoFactor(userId: Long) = "two_factor/$userId"
    fun details(ticker: String) = "details/$ticker"
}