package com.example.kirvana.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FormComponentsTest {

    @get:Rule val rule = createComposeRule()

    @Test fun disabledPrimaryButton_showsReason_andIsNotEnabled() {
        var clicks = 0
        rule.setContent {
            KirvanaTheme {
                PrimaryButton(
                    text = "Create account",
                    onClick = { clicks++ },
                    enabled = false,
                    disabledReason = "Enter your email and a password that meets all 4 needs.",
                )
            }
        }
        rule.onNodeWithText("Create account").assertIsNotEnabled().performClick()
        rule.onNodeWithText("Enter your email and a password that meets all 4 needs.").assertIsDisplayed()
        assertEquals(0, clicks)
    }

    @Test fun enabledPrimaryButton_clicks_andHasNoReason() {
        var clicks = 0
        rule.setContent {
            KirvanaTheme { PrimaryButton(text = "Get started", onClick = { clicks++ }) }
        }
        rule.onNodeWithText("Get started").assertIsEnabled().performClick()
        assertEquals(1, clicks)
    }

    @Test fun textFieldError_showsMessage_andExposesErrorSemantics() {
        val message = "This email is missing its ending. Try margaret.ellis@gmail.com"
        rule.setContent {
            KirvanaTheme {
                KTextField(
                    value = "margaret.ellis@gmail",
                    onValueChange = {},
                    label = "Email",
                    status = FieldStatus.Error,
                    errorMessage = message,
                )
            }
        }
        rule.onNodeWithText(message).assertIsDisplayed()
        rule.onNode(
            hasSetTextAction() and hasContentDescription("Email") and
                SemanticsMatcher.expectValue(SemanticsProperties.Error, message),
        ).assertExists()
    }

    @Test fun passwordToggle_flipsContentDescription() {
        rule.setContent {
            KirvanaTheme {
                var value by remember { mutableStateOf("Sunrise#2026") }
                KTextField(value = value, onValueChange = { value = it }, label = "Password", isPassword = true)
            }
        }
        rule.onNodeWithContentDescription("Show password").performClick()
        rule.onNodeWithContentDescription("Hide password").assertExists()
        rule.onNodeWithContentDescription("Show password").assertDoesNotExist()
        rule.onNodeWithContentDescription("Hide password").performClick()
        rule.onNodeWithContentDescription("Show password").assertExists()
    }

    @Test fun onFocusLost_firesOnlyAfterFieldHadFocus() {
        var lost = 0
        rule.setContent {
            KirvanaTheme {
                Column {
                    KTextField(value = "", onValueChange = {}, label = "Email", onFocusLost = { lost++ },
                        modifier = Modifier.testTag("email"))
                    KTextField(value = "", onValueChange = {}, label = "Password", isPassword = true,
                        modifier = Modifier.testTag("password"))
                }
            }
        }
        rule.waitForIdle()
        assertEquals(0, lost)
        rule.onNode(hasSetTextAction() and hasContentDescription("Email")).performClick()
        rule.waitForIdle()
        assertEquals(0, lost)
        rule.onNode(hasSetTextAction() and hasContentDescription("Password")).performClick()
        rule.waitForIdle()
        assertEquals(1, lost)
    }

    @Test fun otpField_filtersDigits_pasteFillsAll_singleNode() {
        var captured = ""
        rule.setContent {
            KirvanaTheme {
                var code by remember { mutableStateOf("") }
                OtpField(
                    value = code,
                    onValueChange = { code = it; captured = it },
                    visualState = OtpVisualState.Default,
                )
            }
        }
        rule.onNode(hasSetTextAction()).performTextInput("48a2")
        rule.waitForIdle()
        assertEquals("482", captured)
        rule.onNodeWithContentDescription("Verification code, 3 of 6 digits entered").assertExists()

        // Ruling P1: paste starts from an empty field; the sanitizer keeps the first 6 digits of the new value.
        rule.onNode(hasSetTextAction()).performTextReplacement("")
        rule.waitForIdle()
        assertEquals("", captured)
        rule.onNode(hasSetTextAction()).performTextReplacement("482735999")
        rule.waitForIdle()
        assertEquals("482735", captured)
        rule.onAllNodesWithContentDescription("Verification code", substring = true).assertCountEquals(1)
        rule.onNodeWithContentDescription("Verification code, 6 of 6 digits entered").assertExists()
        // The six visual boxes must not leak extra semantics nodes (digits are not separate nodes).
        rule.onAllNodesWithText("4").assertCountEquals(0)
    }

    @Test fun passwordChecklist_headerAndRuleSemantics_forTwoMet() {
        rule.setContent {
            KirvanaTheme {
                PasswordRulesChecklist(met = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER))
            }
        }
        rule.onNodeWithText("Your password needs · 2 of 4 done").assertIsDisplayed()
        rule.onNodeWithContentDescription("One number, done").assertExists()
        rule.onNodeWithContentDescription("At least 8 characters, not done").assertExists()
    }
}
