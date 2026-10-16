package com.example.kirvana.feature.permissions

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ZipCodeDialogTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun saveDisabledUntilFiveDigits_thenSaves() {
        var saved: String? = null
        rule.setContent {
            KirvanaTheme {
                var zip by remember { mutableStateOf("") }
                ZipCodeDialog(zip = zip, onZipChange = { zip = it }, onSave = { saved = zip }, onDismiss = {})
            }
        }
        rule.onNodeWithText("Save").assertIsNotEnabled()
        rule.onNodeWithText("Enter all 5 digits to save.").assertIsDisplayed()

        rule.onNode(hasSetTextAction()).performTextInput("94a11") // letters are filtered out → "9411"
        rule.onNodeWithText("Save").assertIsNotEnabled()

        rule.onNode(hasSetTextAction()).performTextInput("0")
        rule.onNodeWithText("Enter all 5 digits to save.").assertDoesNotExist()
        rule.onNodeWithText("Save").assertIsEnabled().performClick()
        assertEquals("94110", saved)
    }

    @Test
    fun cancelDismisses() {
        var dismissed = false
        rule.setContent {
            KirvanaTheme { ZipCodeDialog(zip = "", onZipChange = {}, onSave = {}, onDismiss = { dismissed = true }) }
        }
        rule.onNodeWithText("Cancel").performClick()
        assertTrue(dismissed)
    }
}
