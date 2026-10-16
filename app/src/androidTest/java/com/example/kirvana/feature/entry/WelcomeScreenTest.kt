package com.example.kirvana.feature.entry

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WelcomeScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var getStarted = 0
    private var logIn = 0

    private fun launch(fontScale: Float? = null) {
        rule.setContent {
            val base = LocalDensity.current
            val density = if (fontScale == null) base else Density(base.density, fontScale)
            CompositionLocalProvider(LocalDensity provides density) {
                KirvanaTheme {
                    WelcomeScreen(onGetStarted = { getStarted++ }, onLogIn = { logIn++ })
                }
            }
        }
    }

    @Test
    fun showsHeroImageAndFeatureCards() {
        launch()
        rule.onNodeWithText("Know your heart with ease").assertIsDisplayed()
        rule.onNodeWithContentDescription("Smiling cardiologist").assertIsDisplayed()
        rule.onNodeWithText("Check your risk").assertIsDisplayed()
        rule.onNodeWithText("10 minutes").assertIsDisplayed()
        rule.onNodeWithText("See a doctor").assertIsDisplayed()
        rule.onNodeWithText("By video").assertIsDisplayed()
    }

    @Test
    fun getStarted_firesCallback() {
        launch()
        rule.onNodeWithText("Get started").performClick()
        assertEquals(1, getStarted)
        assertEquals(0, logIn)
    }

    @Test
    fun logInLink_firesCallback() {
        launch()
        rule.onNodeWithText("Have an account? Log in").performClick()
        assertEquals(1, logIn)
        assertEquals(0, getStarted)
    }

    @Test
    fun hipaaPill_opensPrivacySheet_andGotItClosesIt() {
        launch()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertDoesNotExist()

        rule.onNodeWithText("HIPAA compliant · Data encrypted").performClick()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertIsDisplayed()
        rule.onNodeWithText("We never sell your health information.").assertExists()

        rule.onNodeWithText("Got it").performScrollTo().performClick()
        rule.waitForIdle()
        rule.onNodeWithText(PRIVACY_SHEET_TITLE).assertDoesNotExist()
    }

    @Test
    fun featureCards_sitSideBySide_atDefaultFontScale() {
        launch()
        val check = rule.onNodeWithTag(WELCOME_FEATURE_CHECK_TAG).getBoundsInRoot()
        val doctor = rule.onNodeWithTag(WELCOME_FEATURE_DOCTOR_TAG).getBoundsInRoot()
        assertEquals(check.top, doctor.top)
        assertTrue(doctor.left >= check.right)
    }

    @Test
    fun featureCards_stack_atLargeFontScale() {
        launch(fontScale = 2f)
        // At 200% the cards sit below the fold of the scrolling middle region; scroll them into view
        // so both have real layout bounds before comparing.
        rule.onNodeWithTag(WELCOME_FEATURE_CHECK_TAG).performScrollTo()
        rule.onNodeWithTag(WELCOME_FEATURE_DOCTOR_TAG).performScrollTo()
        val check = rule.onNodeWithTag(WELCOME_FEATURE_CHECK_TAG).getBoundsInRoot()
        val doctor = rule.onNodeWithTag(WELCOME_FEATURE_DOCTOR_TAG).getBoundsInRoot()
        assertTrue("check=$check doctor=$doctor", doctor.top >= check.bottom)
    }
}
