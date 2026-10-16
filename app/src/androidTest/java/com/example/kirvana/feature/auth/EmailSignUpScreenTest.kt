package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Rule
import org.junit.Test

class EmailSignUpScreenTest {

    @get:Rule val rule = createComposeRule()

    private val missingEnding = "This email is missing its ending. Try margaret.ellis@gmail.com"

    private fun launch(): AuthViewModel {
        val vm = AuthViewModel(MockAuthRepository(SystemClock, latencyMs = 0), SessionStore())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                EmailSignUpScreen(
                    state = state,
                    onBack = {},
                    onEmailChange = vm::onEmailChange,
                    onEmailBlur = vm::onEmailBlur,
                    onPasswordChange = vm::onPasswordChange,
                    onCreateAccount = vm::createAccount,
                )
            }
        }
        return vm
    }

    @Test
    fun emptyFormIsDisabledWithReason() {
        launch()
        rule.onNodeWithText("Enter your email and a password that meets all 4 needs.").assertIsDisplayed()
        rule.onNodeWithText("Create account").assertIsNotEnabled()
        rule.onNodeWithText("Your password needs").assertIsDisplayed()
    }

    @Test
    fun blurTriggersEmailErrorNotKeystroke() {
        launch()
        val fields = rule.onAllNodes(hasSetTextAction())
        fields[0].performClick()
        fields[0].performTextInput("margaret.ellis@gmail")
        rule.waitForIdle()
        // Typed but still focused → no error yet.
        rule.onAllNodesWithText(missingEnding).assertCountEquals(0)
        // Move focus to Password → email blurs → error appears.
        fields[1].performClick()
        rule.waitForIdle()
        rule.onAllNodesWithText(missingEnding).onFirst().assertIsDisplayed()
        rule.onNodeWithText("Fix your email and finish the 4 password needs left.").assertIsDisplayed()
    }

    @Test
    fun validFormEnablesCreateAccount() {
        launch()
        val fields = rule.onAllNodes(hasSetTextAction())
        fields[0].performClick()
        fields[0].performTextInput("margaret.ellis@gmail.com")
        fields[1].performClick()
        fields[1].performTextInput("Sunrise#2026")
        rule.onNodeWithText("All 4 needs met").assertIsDisplayed()
        rule.onNodeWithText("Create account").assertIsEnabled()
    }
}
