package com.example.kirvana.feature.auth

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LoginScreenTest {

    @get:Rule val rule = createComposeRule()

    @Test
    fun forgotPasswordAndSocialGridCallBack() {
        var forgot = 0; var google = 0; var apple = 0; var phone = 0
        rule.setContent {
            KirvanaTheme {
                LoginScreen(
                    state = AuthUiState(email = "margaret.ellis@gmail.com"),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {},
                    onForgotPassword = { forgot++ }, onLogIn = {},
                    onGoogle = { google++ }, onApple = { apple++ }, onPhone = { phone++ },
                    onCreateAccount = {},
                )
            }
        }
        rule.onNodeWithText("Forgot password?").performClick()
        rule.onNodeWithContentDescription("Log in with Google").performClick()
        rule.onNodeWithContentDescription("Log in with Apple").performClick()
        rule.onNodeWithContentDescription("Log in with phone").performClick()
        assertEquals(listOf(1, 1, 1, 1), listOf(forgot, google, apple, phone))
    }

    @Test
    fun loginErrorIsShownAsText() {
        rule.setContent {
            KirvanaTheme {
                LoginScreen(
                    state = AuthUiState(loginError = AuthViewModel.LOGIN_FAILED),
                    onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {},
                    onForgotPassword = {}, onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
                )
            }
        }
        rule.onNodeWithText("Check your email and password and try again.").assertIsDisplayed()
    }
}
