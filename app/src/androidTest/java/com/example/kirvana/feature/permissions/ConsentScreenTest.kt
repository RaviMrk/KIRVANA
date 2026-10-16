package com.example.kirvana.feature.permissions

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ConsentScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private val session = SessionStore()
    private val vm = ConsentViewModel(session)
    private var continued = false
    private var learnMore: ConsentItem? = null

    private fun setContent() = rule.setContent {
        KirvanaTheme {
            ConsentRoute(
                vm = vm,
                onBack = {},
                onLearnMore = { learnMore = it },
                onContinue = { continued = true },
            )
        }
    }

    @Test
    fun continueDisabledUntilHipaaChecked() {
        setContent()
        rule.onNodeWithText("Continue").assertIsNotEnabled()
        rule.onNodeWithText("Agree to the HIPAA Authorization to continue.").assertIsDisplayed()
        rule.onNodeWithText("Required").assertIsDisplayed()

        rule.onNode(hasText("I agree") and isToggleable()).assertIsOff().performClick()
        rule.onNode(hasText("I agree") and isToggleable()).assertIsOn()
        rule.onNodeWithText("Agreed").assertIsDisplayed()
        rule.onNodeWithText("Required").assertDoesNotExist()
        rule.onNodeWithText("Agree to the HIPAA Authorization to continue.").assertDoesNotExist()

        rule.onNodeWithText("Continue").assertIsEnabled().performClick()
        assertTrue(continued)
        assertTrue(session.consents.value.hipaaAgreed)
    }

    @Test
    fun switchLabelTextFlips() {
        setContent()
        rule.onAllNodesWithText("Optional · Off").assertCountEquals(2)
        rule.onNode(hasText("Personalised tips") and isToggleable()).performScrollTo().performClick()
        rule.onNode(hasText("Personalised tips") and isToggleable()).assertIsOn()
        rule.onNodeWithText("Optional · On").assertIsDisplayed()
        rule.onAllNodesWithText("Optional · Off").assertCountEquals(1)
    }

    @Test
    fun learnMoreOpensMatchingItem() {
        setContent()
        rule.onAllNodesWithText("Learn more")[2].performScrollTo().performClick()
        assertEquals(ConsentItem.RESEARCH, learnMore)
    }
}
