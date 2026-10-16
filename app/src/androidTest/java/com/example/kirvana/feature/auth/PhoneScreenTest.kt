package com.example.kirvana.feature.auth

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.core.SystemClock
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class PhoneScreenTest {

    @get:Rule val rule = createComposeRule()

    private fun launch() {
        val vm = AuthViewModel(MockAuthRepository(SystemClock, latencyMs = 0), SessionStore())
        rule.setContent {
            KirvanaTheme {
                val state by vm.state.collectAsState()
                var open by remember { mutableStateOf(false) }
                var query by remember { mutableStateOf("") }
                PhoneScreen(
                    state = state, pickerOpen = open, countryQuery = query,
                    onBack = {}, onPhoneChange = vm::onPhoneChange,
                    onOpenCountryPicker = { open = true }, onCountryQueryChange = { query = it },
                    onCountrySelected = vm::onCountrySelected,
                    onDismissCountryPicker = { open = false; query = "" },
                    onSendCode = vm::sendSmsCode,
                )
            }
        }
    }

    @Test
    fun sendCodeDisabledUntilTenDigits() {
        launch()
        rule.onNodeWithText("Enter your 10-digit mobile number.").assertIsDisplayed()
        rule.onNodeWithText("Send code").assertIsNotEnabled()
        rule.onNodeWithContentDescription("Mobile number").performTextInput("555012")
        rule.onNodeWithText("4 more numbers to go.").assertIsDisplayed()
        rule.onNodeWithContentDescription("Mobile number").performTextInput("3456")
        rule.onNodeWithText("Send code").assertIsEnabled()
    }

    @Test
    fun countryPickerSearchesAndSelects() {
        launch()
        rule.onNodeWithContentDescription("Country: United States, plus 1").performClick()
        rule.onNodeWithText("Choose your country").assertIsDisplayed()
        rule.onNodeWithText("United States").assertIsSelected()
        rule.onNodeWithContentDescription("Search country or code").performTextInput("mex")
        assertTrue(rule.onAllNodesWithText("Canada").fetchSemanticsNodes().isEmpty())
        rule.onNodeWithText("Mexico").performClick()
        rule.waitUntil(3_000) { rule.onAllNodesWithText("Choose your country").fetchSemanticsNodes().isEmpty() }
        rule.onNodeWithContentDescription("Country: Mexico, plus 52").assertIsDisplayed()
    }
}
