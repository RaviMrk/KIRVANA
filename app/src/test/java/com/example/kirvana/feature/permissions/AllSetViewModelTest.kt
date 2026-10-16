package com.example.kirvana.feature.permissions

import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AllSetViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun titleUsesNickname() {
        val session = SessionStore()
        session.updateProfile { it.copy(firstName = "Margaret", nickname = "Maggie") }
        assertEquals("You're all set, Maggie", AllSetViewModel(session).title.value)
    }

    @Test
    fun titleFallsBackToFirstNameWhenNicknameBlank() {
        val session = SessionStore()
        session.updateProfile { it.copy(firstName = "Margaret", nickname = null) }
        assertEquals("You're all set, Margaret", AllSetViewModel(session).title.value)
    }

    @Test
    fun titleWithoutAnyNameHasNoTrailingComma() {
        assertEquals("You're all set", AllSetViewModel(SessionStore()).title.value)
        assertEquals("You're all set", AllSetViewModel.allSetTitle("   "))
    }

    @Test
    fun titleFollowsProfileUpdates() = runTest(mainRule.dispatcher) {
        val session = SessionStore()
        val vm = AllSetViewModel(session)
        backgroundScope.launch { vm.title.collect {} }
        session.updateProfile { it.copy(firstName = "Margaret", nickname = "Maggie") }
        advanceUntilIdle()
        assertEquals("You're all set, Maggie", vm.title.value)
    }
}
