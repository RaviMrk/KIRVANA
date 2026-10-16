package com.example.kirvana.feature.auth

import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private val clock = FakeClock()
    private lateinit var session: SessionStore
    private lateinit var vm: AuthViewModel

    @Before
    fun setUp() {
        session = SessionStore()
        vm = AuthViewModel(MockAuthRepository(clock), session)
    }

    // ---- blur rules -------------------------------------------------------

    @Test
    fun `typing an invalid email shows no error before blur`() {
        vm.onEmailChange("margaret.ellis@gmail")
        assertNull(vm.state.value.emailError)
        assertEquals(FieldStatus.Default, vm.state.value.emailStatus)
    }

    @Test
    fun `blur on an invalid email shows the error`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        val s = vm.state.value
        assertTrue(s.emailError is EmailError.MissingEnding)
        assertEquals("This email is missing its ending. Try margaret.ellis@gmail.com", s.emailErrorMessage)
        assertEquals(FieldStatus.Error, s.emailStatus)
        assertTrue(s.emailTouched)
    }

    @Test
    fun `blur on an empty email shows no error`() {
        vm.onEmailBlur()
        assertNull(vm.state.value.emailError)
        assertTrue(vm.state.value.emailTouched)
    }

    @Test
    fun `fixing the email after blur clears the error immediately`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        vm.onEmailChange("margaret.ellis@gmail.com")
        assertNull(vm.state.value.emailError)
        assertEquals(FieldStatus.Valid, vm.state.value.emailStatus)
    }

    @Test
    fun `a new mistake after the error cleared waits for the next blur`() {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onEmailBlur()
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onEmailChange("margaret.ellis@")
        assertNull(vm.state.value.emailError)
        vm.onEmailBlur()
        assertTrue(vm.state.value.emailError != null)
    }

    @Test
    fun `whitespace is stripped from email`() {
        vm.onEmailChange(" margaret.ellis@gmail.com ")
        assertEquals("margaret.ellis@gmail.com", vm.state.value.email)
    }

    @Test
    fun `clearPassword empties the password and its rules`() {
        vm.onPasswordChange("Str0ng!pass")
        vm.clearPassword()
        assertEquals("", vm.state.value.password)
        assertTrue(vm.state.value.passwordRules.isEmpty())
    }

    // ---- password + canCreateAccount -------------------------------------

    @Test
    fun `password rules tick live`() {
        vm.onPasswordChange("S")
        assertEquals(setOf(PasswordRule.CAPITAL), vm.state.value.passwordRules)
        vm.onPasswordChange("Sunrise#2026")
        assertEquals(PasswordRule.entries.toSet(), vm.state.value.passwordRules)
    }

    @Test
    fun `canCreateAccount needs a valid email and all four rules`() {
        assertFalse(vm.state.value.canCreateAccount)
        vm.onEmailChange("margaret.ellis@gmail.com")
        assertFalse(vm.state.value.canCreateAccount)
        vm.onPasswordChange("Sunrise2026")              // no symbol
        assertFalse(vm.state.value.canCreateAccount)
        vm.onPasswordChange("Sunrise#2026")
        assertTrue(vm.state.value.canCreateAccount)
        vm.onEmailChange("margaret.ellis@gmail")        // invalid again
        assertFalse(vm.state.value.canCreateAccount)
    }

    // ---- session + phone --------------------------------------------------

    @Test
    fun `email phone and country are written to the session`() {
        val mexico = Countries.all.first { it.iso == "MX" }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPhoneChange("(555) 012-3456")
        vm.onCountrySelected(mexico)
        assertEquals("margaret.ellis@gmail.com", session.email)
        assertEquals("5550123456", session.phoneDigits)
        assertEquals(mexico, session.country)
        assertEquals(mexico, vm.state.value.country)
    }

    @Test
    fun `state starts from the session values`() {
        session.email = "margaret.ellis@gmail.com"
        session.phoneDigits = "555012"
        val fresh = AuthViewModel(MockAuthRepository(clock), session)
        assertEquals("margaret.ellis@gmail.com", fresh.state.value.email)
        assertEquals("555012", fresh.state.value.phoneDigits)
    }

    @Test
    fun `phone keeps at most 10 digits and drops a pasted leading 1`() {
        assertEquals("5550123456", normalizePhoneDigits("+1 (555) 012-3456"))
        assertEquals("5550123456", normalizePhoneDigits("55501234567"))
        assertEquals("555", normalizePhoneDigits("5a5b5"))
        vm.onPhoneChange("5550123456")
        assertTrue(vm.state.value.canSendCode)
        vm.onPhoneChange("555012345")
        assertFalse(vm.state.value.canSendCode)
    }

    // ---- logIn ------------------------------------------------------------

    @Test
    fun `logIn success emits LoggedIn and clears loading`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail.com")
        vm.onPasswordChange("anything")
        vm.logIn()
        runCurrent()
        assertTrue(vm.state.value.loginLoading)
        advanceUntilIdle()
        assertFalse(vm.state.value.loginLoading)
        assertNull(vm.state.value.loginError)
        assertEquals(listOf<AuthEvent>(AuthEvent.LoggedIn), events)
    }

    @Test
    fun `logIn failure shows the message and emits nothing`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.onEmailChange("margaret.ellis@gmail")
        vm.onPasswordChange("anything")
        vm.logIn()
        advanceUntilIdle()
        assertEquals("Check your email and password and try again.", vm.state.value.loginError)
        assertTrue(events.isEmpty())
    }

    @Test
    fun `typing after a failed log in clears the login error`() = runTest {
        vm.onEmailChange("margaret.ellis@gmail")
        vm.logIn()
        advanceUntilIdle()
        vm.onPasswordChange("x")
        assertNull(vm.state.value.loginError)
    }

    @Test
    fun `social sign in emits SocialSignedIn and ignores double taps`() = runTest {
        val events = mutableListOf<AuthEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(events) }
        vm.signInWith(SocialProvider.GOOGLE)
        vm.signInWith(SocialProvider.APPLE)
        runCurrent()
        assertEquals(SocialProvider.GOOGLE, vm.state.value.socialLoading)
        advanceUntilIdle()
        assertNull(vm.state.value.socialLoading)
        assertEquals(listOf<AuthEvent>(AuthEvent.SocialSignedIn), events)
    }
}
