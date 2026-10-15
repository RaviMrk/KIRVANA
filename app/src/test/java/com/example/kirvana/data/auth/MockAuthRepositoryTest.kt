@file:OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)

package com.example.kirvana.data.auth

import com.example.kirvana.data.auth.MockAuthRepository.Companion.CODE_TTL_MS
import com.example.kirvana.data.auth.MockAuthRepository.Companion.MOCK_CODE
import com.example.kirvana.testutil.FakeClock
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MockAuthRepositoryTest {

    private val clock = FakeClock(nowMs = 1_000_000L)
    private val repo = MockAuthRepository(clock)

    @Test
    fun correctCodeSucceeds() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun wrongCodeDecrementsTries() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Wrong(triesLeft = 2), repo.verifyCode("000000"))
        assertEquals(VerifyResult.Wrong(triesLeft = 1), repo.verifyCode("111111"))
    }

    @Test
    fun threeWrongCodesLock() = runTest {
        repo.sendCode(OtpChannel.EMAIL, "margaret.ellis@gmail.com")
        repo.verifyCode("000000")
        repo.verifyCode("000000")
        assertEquals(VerifyResult.Locked, repo.verifyCode("000000"))
        // Even the right code is refused once locked.
        assertEquals(VerifyResult.Locked, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun codeStillValidJustBeforeTenMinutes() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        clock.advance(CODE_TTL_MS - 1)
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun codeExpiresAtTenMinutes() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        clock.advance(CODE_TTL_MS)
        assertEquals(VerifyResult.Expired, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun verifyingBeforeAnyCodeWasSentIsExpired() = runTest {
        assertEquals(VerifyResult.Expired, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun resendResetsTries() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        repo.verifyCode("000000")
        repo.verifyCode("000000")
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Wrong(triesLeft = 2), repo.verifyCode("000000"))
    }

    @Test
    fun resendUnlocksAndRestartsTimer() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        repeat(3) { repo.verifyCode("000000") }
        clock.advance(CODE_TTL_MS + 5)
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(VerifyResult.Success, repo.verifyCode(MOCK_CODE))
    }

    @Test
    fun callsTakeMockLatency() = runTest {
        repo.sendCode(OtpChannel.SMS, "5550123456")
        assertEquals(600L, currentTime)
    }

    @Test
    fun logInNeedsValidEmailAndPassword() = runTest {
        assertTrue(repo.logIn("margaret.ellis@gmail.com", "Sunrise#2026").isSuccess)
        val badEmail = repo.logIn("margaret.ellis@gmail", "Sunrise#2026")
        assertTrue(badEmail.isFailure)
        assertEquals("Check your email and password and try again.", badEmail.exceptionOrNull()?.message)
        assertTrue(repo.logIn("margaret.ellis@gmail.com", "").isFailure)
    }

    @Test
    fun emailSignUpNeedsAllPasswordRules() = runTest {
        assertTrue(repo.startEmailSignUp("margaret.ellis@gmail.com", "Sunrise#2026").isSuccess)
        assertTrue(repo.startEmailSignUp("margaret.ellis@gmail.com", "Sunris1").isFailure)
        assertTrue(repo.startEmailSignUp("margaret.ellis", "Sunrise#2026").isFailure)
    }

    @Test
    fun socialSignInAndPasswordResetAlwaysSucceed() = runTest {
        assertTrue(repo.signInWithProvider(SocialProvider.GOOGLE).isSuccess)
        assertTrue(repo.signInWithProvider(SocialProvider.APPLE).isSuccess)
        assertTrue(repo.sendPasswordReset("unknown@example.com").isSuccess)
    }
}
