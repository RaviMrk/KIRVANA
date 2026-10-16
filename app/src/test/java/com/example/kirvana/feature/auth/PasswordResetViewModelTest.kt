package com.example.kirvana.feature.auth

import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.domain.validation.EmailError
import com.example.kirvana.testutil.FakeClock
import com.example.kirvana.testutil.MainDispatcherRule
import com.example.kirvana.ui.components.FieldStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordResetViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun vm(email: String? = null) = PasswordResetViewModel(
        MockAuthRepository(FakeClock()),
        SavedStateHandle(if (email == null) emptyMap() else mapOf("email" to email)),
    )

    private fun TestScope.events(vm: PasswordResetViewModel): MutableList<PasswordResetEvent> {
        val list = mutableListOf<PasswordResetEvent>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.events.toList(list) }
        return list
    }

    @Test fun `email is prefilled from the route argument`() =
        assertEquals("margaret.ellis@gmail.com", vm("margaret.ellis@gmail.com").state.value.email)

    @Test fun `missing argument means empty email`() = assertEquals("", vm().state.value.email)

    @Test fun `no error while typing, error on blur`() {
        val v = vm()
        v.onEmailChange("margaret.ellis@gmail")
        assertNull(v.state.value.emailError)
        v.onEmailBlur()
        assertTrue(v.state.value.emailError is EmailError.MissingEnding)
        assertEquals(FieldStatus.Error, v.state.value.emailStatus)
    }

    @Test fun `sendLink with an invalid email shows the error and sends nothing`() = runTest {
        val v = vm("margaret.ellis@gmail")
        val events = events(v)
        v.sendLink()
        advanceUntilIdle()
        assertTrue(v.state.value.emailError != null)
        assertTrue(events.isEmpty())
    }

    @Test fun `sendLink with a valid email emits LinkSent`() = runTest {
        val v = vm("margaret.ellis@gmail.com")
        val events = events(v)
        v.sendLink()
        assertTrue(v.state.value.sending)
        advanceUntilIdle()
        assertEquals(listOf<PasswordResetEvent>(PasswordResetEvent.LinkSent("margaret.ellis@gmail.com")), events)
        assertEquals(false, v.state.value.sending)
    }

    @Test fun `resend emits SentAgain`() = runTest {
        val v = vm("margaret.ellis@gmail.com")
        val events = events(v)
        v.resend()
        advanceUntilIdle()
        assertEquals(listOf<PasswordResetEvent>(PasswordResetEvent.SentAgain), events)
    }
}
