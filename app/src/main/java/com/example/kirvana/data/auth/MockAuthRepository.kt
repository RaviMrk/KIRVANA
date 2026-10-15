package com.example.kirvana.data.auth

import com.example.kirvana.core.Clock
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** No backend: every call waits [latencyMs] and answers from local rules. */
class MockAuthRepository(
    private val clock: Clock,
    private val latencyMs: Long = 600,
) : AuthRepository {

    companion object {
        const val MOCK_CODE = "482735"
        const val MAX_TRIES = 3
        const val CODE_TTL_MS = 10 * 60_000L
        const val RESEND_COOLDOWN_MS = 60_000L
    }

    private val mutex = Mutex()
    private var triesLeft = MAX_TRIES
    private var issuedAt: Long? = null

    override suspend fun logIn(email: String, password: String): Result<Unit> {
        delay(latencyMs)
        return if (EmailValidator.validate(email) == null && password.isNotEmpty()) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Check your email and password and try again."))
        }
    }

    override suspend fun signInWithProvider(provider: SocialProvider): Result<Unit> {
        delay(latencyMs)
        return Result.success(Unit)
    }

    override suspend fun startEmailSignUp(email: String, password: String): Result<Unit> {
        delay(latencyMs)
        val allRulesMet = PasswordRules.evaluate(password).size == PasswordRule.entries.size
        return if (EmailValidator.validate(email) == null && allRulesMet) {
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Fix your email and password and try again."))
        }
    }

    override suspend fun sendCode(channel: OtpChannel, destination: String): Result<Unit> {
        delay(latencyMs)
        mutex.withLock {
            triesLeft = MAX_TRIES
            issuedAt = clock.now()
        }
        return Result.success(Unit)
    }

    override suspend fun verifyCode(code: String): VerifyResult {
        delay(latencyMs)
        return mutex.withLock {
            val issued = issuedAt
            when {
                issued == null || clock.now() - issued >= CODE_TTL_MS -> VerifyResult.Expired
                triesLeft <= 0 -> VerifyResult.Locked
                code == MOCK_CODE -> VerifyResult.Success
                else -> {
                    triesLeft -= 1
                    if (triesLeft == 0) VerifyResult.Locked else VerifyResult.Wrong(triesLeft)
                }
            }
        }
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> {
        delay(latencyMs)
        return Result.success(Unit)
    }
}
