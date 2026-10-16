package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class PasswordResetScreensTest {

    @get:Rule val rule = createComposeRule()

    private fun resetVm() = PasswordResetViewModel(
        MockAuthRepository(SystemClock, latencyMs = 0),
        SavedStateHandle(mapOf("email" to "margaret.ellis@gmail.com")),
    )

    @Test
    fun forgotPasswordShowsPrefilledEmail() {
        rule.setContent {
            KirvanaTheme {
                ForgotPasswordScreen(
                    state = PasswordResetUiState(email = "margaret.ellis@gmail.com"),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onSend = {}, onBackToLogIn = {},
                )
            }
        }
        rule.onNodeWithText("Forgot your password?").assertIsDisplayed()
        rule.onNodeWithText("margaret.ellis@gmail.com").assertIsDisplayed()
        rule.onNodeWithText("Send reset link").assertIsDisplayed()
        rule.onNodeWithText("Back to log in").assertIsDisplayed()
    }

    @Test
    fun resendEmailShowsSnackbar() {
        val host = SnackbarHostState()
        val vm = resetVm()
        rule.setContent {
            KirvanaTheme {
                CompositionLocalProvider(LocalSnackbarHostState provides host) {
                    Box {
                        CheckEmailRoute(vm = vm, onBackToLogIn = {})
                        SnackbarHost(host)
                    }
                }
            }
        }
        rule.onNodeWithText("Check your email").assertIsDisplayed()
        rule.onNodeWithText("Resend email").performClick()
        rule.waitUntil(5_000) { rule.onAllNodesWithText("Email sent again").fetchSemanticsNodes().isNotEmpty() }
    }

    @Test
    fun closeAndBackToLogInBothReturn() {
        var back = 0
        rule.setContent {
            KirvanaTheme {
                CompositionLocalProvider(LocalSnackbarHostState provides SnackbarHostState()) {
                    CheckEmailRoute(vm = resetVm(), onBackToLogIn = { back++ })
                }
            }
        }
        rule.onNodeWithContentDescription("Close").performClick()
        rule.onNodeWithText("Back to log in").performClick()
        assertEquals(2, back)
    }
}
