package com.example.kirvana.feature.permissions

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class AllSetScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun showsTitleAndRoutesBothActions() {
        val clicks = mutableListOf<String>()
        rule.setContent {
            KirvanaTheme {
                AllSetScreen(
                    title = AllSetViewModel.allSetTitle("Maggie"),
                    onStartCheck = { clicks += "check" },
                    onGoHome = { clicks += "home" },
                )
            }
        }
        rule.onNodeWithText("You're all set, Maggie").assertIsDisplayed()
        rule.onNodeWithText("Takes about 10 minutes").assertIsDisplayed()
        rule.onNodeWithText("Start heart risk check").performClick()
        rule.onNodeWithText("Go to Home").performClick()
        assertEquals(listOf("check", "home"), clicks)
    }

    @Test
    fun fallbackTitleWhenNoName() {
        rule.setContent {
            KirvanaTheme { AllSetScreen(title = AllSetViewModel.allSetTitle(""), onStartCheck = {}, onGoHome = {}) }
        }
        rule.onNodeWithText("You're all set").assertIsDisplayed()
    }
}
