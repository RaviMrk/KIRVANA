package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EmailSignUpTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val none = emptySet<PasswordRule>()
    private val two = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER)
    private val three = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER, PasswordRule.SYMBOL)
    private val all = PasswordRule.entries.toSet()
    private val wrongEmail: EmailError = EmailValidator.validate("margaret.ellis@gmail")!!

    // ---- disabledReason (pure) -------------------------------------------

    @Test fun `empty form`() =
        assertEquals("Enter your email and a password that meets all 4 needs.", disabledReason(EmailError.Empty, none))

    @Test fun `S-06b wrong email and 2 needs left`() =
        assertEquals("Fix your email and finish the 2 password needs left.", disabledReason(wrongEmail, two))

    @Test fun `wrong email and 1 need left is singular`() =
        assertEquals("Fix your email and finish the 1 password need left.", disabledReason(wrongEmail, three))

    @Test fun `wrong email and nothing met`() =
        assertEquals("Fix your email and finish the 4 password needs left.", disabledReason(wrongEmail, none))

    @Test fun `wrong email only`() = assertEquals("Fix your email.", disabledReason(wrongEmail, all))

    @Test fun `empty email and partial password`() =
        assertEquals("Enter your email and finish the 2 password needs left.", disabledReason(EmailError.Empty, two))

    @Test fun `empty email only`() = assertEquals("Enter your email.", disabledReason(EmailError.Empty, all))

    @Test fun `valid email and no password`() =
        assertEquals("Enter a password that meets all 4 needs.", disabledReason(null, none))

    @Test fun `valid email and 2 needs left`() =
        assertEquals("Finish the 2 password needs left.", disabledReason(null, two))

    @Test fun `valid email and 1 need left`() =
        assertEquals("Finish the 1 password need left.", disabledReason(null, three))

    @Test fun `everything valid`() = assertNull(disabledReason(null, all))

    // ---- state extension: never imply an error before blur ---------------

    @Test fun `untouched invalid email reads as enter your email`() {
        val s = AuthUiState(email = "margaret.ellis@gmail", passwordRules = two, emailTouched = false)
        assertEquals("Enter your email and finish the 2 password needs left.", s.createAccountDisabledReason)
    }

    @Test fun `touched invalid email reads as fix your email`() {
        val s = AuthUiState(email = "margaret.ellis@gmail", passwordRules = two, emailTouched = true, emailError = wrongEmail)
        assertEquals("Fix your email and finish the 2 password needs left.", s.createAccountDisabledReason)
    }

    @Test fun `valid form has no reason`() {
        val s = AuthUiState(email = "margaret.ellis@gmail.com", passwordRules = all, emailTouched = true)
        assertNull(s.createAccountDisabledReason)
    }

    // ---- createAccount ----------------------------------------------------

    @Test fun `createAccount sends the email code and emits EmailCodeSent`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("Sunrise#2026")
        vm.createAccount()
        assertTrue(vm.state.value.signUpLoading)
        advanceUntilIdle()
        assertEquals(listOf<AuthEvent>(AuthEvent.EmailCodeSent), events)
        assertEquals(false, vm.state.value.signUpLoading)
    }

    @Test fun `createAccount does nothing while the form is invalid`() = runTest {
        val vm = AuthViewModel(MockAuthRepository(FakeClock()), SessionStore())
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("Sunrise2026")
        vm.createAccount()
        advanceUntilIdle()
        assertTrue(events.isEmpty())
    }
}
