package com.example.myapplication.security

import dev.samstevens.totp.code.DefaultCodeGenerator
import dev.samstevens.totp.code.DefaultCodeVerifier
import dev.samstevens.totp.code.HashingAlgorithm
import dev.samstevens.totp.secret.DefaultSecretGenerator
import dev.samstevens.totp.time.SystemTimeProvider
import dev.samstevens.totp.time.TimeProvider

object TotpManager {

    private val timeProvider: TimeProvider = SystemTimeProvider()
    private val codeGenerator = DefaultCodeGenerator(HashingAlgorithm.SHA1)

    private val codeVerifier = DefaultCodeVerifier(codeGenerator, timeProvider).apply {
        setTimePeriod(30)
        setAllowedTimePeriodDiscrepancy(1)
    }

    fun generateSecret(): String {
        return DefaultSecretGenerator().generate()
    }

    fun buildOtpAuthUrl(
        issuer: String,
        accountName: String,
        secret: String
    ): String {
        val encodedIssuer = issuer.replace(" ", "%20")
        val encodedAccount = accountName.replace(" ", "%20")

        return "otpauth://totp/$encodedIssuer:$encodedAccount" +
                "?secret=$secret&issuer=$encodedIssuer&algorithm=SHA1&digits=6&period=30"
    }

    fun verifyCode(secret: String, code: String): Boolean {
        if (code.length != 6 || code.any { !it.isDigit() }) return false
        return codeVerifier.isValidCode(secret, code)
    }
}