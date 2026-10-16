package com.example.kirvana.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KirvanaRootTest {

    @get:Rule
    val rule = createComposeRule()

    @Before
    fun setUp() {
        rule.setContent { KirvanaTheme { KirvanaRoot() } }
    }

    private fun click(text: String) {
        rule.onNodeWithText(text).performClick()
        rule.waitForIdle()
    }

    private fun assertScreen(label: String) {
        rule.onNodeWithText(label).assertIsDisplayed()
    }

    private fun bottomNav() = rule.onNodeWithTag(BOTTOM_NAV_TAG)

    private fun clickTab(label: String) {
        rule.onNode(hasText(label) and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))).performClick()
        rule.waitForIdle()
    }

    private fun goToAllSet() {
        click("Continue")
        assertScreen("S-02 Welcome")
        click("Get started")
        assertScreen("S-03 Tour")
        click("Skip")
        assertScreen("S-04 Create account")
        click("Continue with Google")
        assertScreen("S-10 Profile")
        click("Finish profile")
        assertScreen("S-11 Location")
        click("Not now")
        assertScreen("S-12 Your privacy")
        click("Continue")
        assertScreen("S-13 Notifications")
        click("Maybe later")
        assertScreen("S-14 All set")
    }

    @Test
    fun startsAtSplashWithoutBottomNav() {
        assertScreen("S-01 Splash")
        bottomNav().assertDoesNotExist()
    }

    @Test
    fun onboardingStubsLeadToHomeWithBottomNav() {
        goToAllSet()
        bottomNav().assertDoesNotExist()
        click("Go to Home")
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()
    }

    @Test
    fun startHeartRiskCheckOpensCheckTabAndBackGoesHome() {
        goToAllSet()
        click("Start heart risk check")
        rule.onNodeWithText("Check is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()
        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
    }

    @Test
    fun bottomNavVisibleOnTabsHiddenOnArticle() {
        click("Continue")
        click("Log in")
        assertScreen("S-05 Log in")
        click("Log in")
        rule.onNodeWithText("Home is coming soon.").assertIsDisplayed()
        bottomNav().assertIsDisplayed()

        clickTab("Learn")
        assertScreen("S-15 Learn")
        bottomNav().assertIsDisplayed()

        click("Open article")
        assertScreen("S-16 Article · bp-explained")
        bottomNav().assertDoesNotExist()

        Espresso.pressBack()
        rule.waitForIdle()
        assertScreen("S-15 Learn")
        bottomNav().assertIsDisplayed()
    }

    @Test
    fun forgotPasswordRoundTripReturnsToLogin() {
        click("Continue")
        click("Log in")
        click("Forgot password?")
        assertScreen("S-09a Forgot password")
        click("Send")
        assertScreen("S-09b Check your email · margaret.ellis@gmail.com")
        click("Back to log in")
        assertScreen("S-05 Log in")
    }

    @Test
    fun phoneSignUpPassesChannelToOtp() {
        click("Continue")
        click("Get started")
        click("Skip")
        click("Continue with phone")
        assertScreen("S-07 Phone number")
        click("Send code")
        assertScreen("S-08 Verify code · SMS")
        click("Change number or email")
        assertScreen("S-07 Phone number")
    }
}
