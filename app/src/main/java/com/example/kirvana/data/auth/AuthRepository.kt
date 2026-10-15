package com.example.kirvana.data.auth

enum class SocialProvider { GOOGLE, APPLE }

enum class OtpChannel { SMS, EMAIL }

sealed interface VerifyResult {
    data object Success : VerifyResult
    data class Wrong(val triesLeft: Int) : VerifyResult
    data object Expired : VerifyResult
    data object Locked : VerifyResult
}

interface AuthRepository {
    suspend fun logIn(email: String, password: String): Result<Unit>
    suspend fun signInWithProvider(provider: SocialProvider): Result<Unit>
    suspend fun startEmailSignUp(email: String, password: String): Result<Unit>
    /** (Re)issues a code: resets tries to MAX_TRIES and restarts the 10-minute timer. */
    suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit>
    suspend fun verifyCode(code: String): VerifyResult
    /** Always succeeds, so the app never reveals whether an account exists. */
    suspend fun sendPasswordReset(email: String): Result<Unit>
}
