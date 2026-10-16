package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.SavedStateHandle
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class OtpScreenTest {

    @get:Rule val rule = createComposeRule()
    private var continued = 0

    private fun launch(channel: OtpChannel = OtpChannel.SMS) {
        val auth = MockAuthRepository(SystemClock, latencyMs = 0)
        runBlocking { auth.sendCode(channel, "(555) 012-3456") }
        val vm = OtpViewModel(channel, "(555) 012-3456", auth, SystemClock, SavedStateHandle())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                OtpScreen(
                    state = state,
                    onBack = {}, onChangeDestination = {},
                    onCodeChange = vm::onCodeChange, onVerify = vm::verify, onTryAgain = vm::tryAgain,
                    onResend = vm::resend, onSendNewCode = vm::sendNewCode, onContinue = { continued++ },
                )
            }
        }
    }

    private fun waitForText(text: String) =
        rule.waitUntil(5_000) { rule.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }

    @Test
    fun defaultStateExplainsDisabledVerify() {
        launch()
        rule.onNodeWithText("Enter the 6-digit code").assertIsDisplayed()
        rule.onNodeWithText("Enter all 6 numbers to continue.").assertIsDisplayed()
        rule.onNodeWithText("Verify").assertIsNotEnabled()
        rule.onNodeWithText("Change number").assertIsDisplayed()
    }

    @Test
    fun wrongCodeThenTryAgainClearsAndFocusesField() {
        launch()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").performTextInput("111111")
        rule.onNodeWithText("Verify").performClick()
        waitForText("Try again")
        rule.onNodeWithText("That code doesn't match. Check your texts and try again. You have 2 tries left.").assertIsDisplayed()
        rule.onNodeWithText("Try again").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").assertIsFocused()
    }

    @Test
    fun successNeedsContinueTap() {
        launch()
        rule.onNodeWithContentDescription("Verification code, 0 of 6 digits entered").performTextInput("482735")
        rule.onNodeWithText("Verify").performClick()
        waitForText("Phone number confirmed")
        rule.mainClock.advanceTimeBy(3_000)
        assertEquals(0, continued)                       // no auto-redirect
        rule.onNodeWithText("Continue").performClick()
        assertEquals(1, continued)
    }

    @Test
    fun emailVariantShowsSpamHint() {
        launch(OtpChannel.EMAIL)
        rule.onNodeWithText("Check your email for a code").assertIsDisplayed()
        rule.onNodeWithText("Not in your inbox? Check your Spam or Promotions folder.").assertIsDisplayed()
        rule.onNodeWithText("Change email").assertIsDisplayed()
    }
}
