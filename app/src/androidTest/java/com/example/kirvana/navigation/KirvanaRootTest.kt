package com.example.kirvana.navigation

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.test.espresso.Espresso
import androidx.test.espresso.NoActivityResumedException
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.MainActivity
import com.example.kirvana.e2e.LONG
import com.example.kirvana.e2e.bottomNavExists
import com.example.kirvana.e2e.logInToHome
import com.example.kirvana.e2e.tap
import com.example.kirvana.e2e.tapTab
import com.example.kirvana.e2e.waitForGone
import com.example.kirvana.e2e.waitForText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Navigation-shell behaviour against the real screens: bottom-nav visibility and back-stack rules.
 * The full click-through journeys live in the e2e package.
 */
@RunWith(AndroidJUnit4::class)
class KirvanaRootTest {

    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startsAtSplashWithoutBottomNav() {
        with(rule) {
            waitForText("Know your heart before it speaks.")
            onNode(androidx.compose.ui.test.hasText("Know your heart before it speaks.")).assertIsDisplayed()
            check(!bottomNavExists())
        }
    }

    @Test
    fun entryAndAuthScreensHaveNoBottomNav() {
        with(rule) {
            waitForText("Know your heart with ease")
            check(!bottomNavExists())
            tap("Get started")
            waitForText("Skip"); tap("Skip")
            waitForText("Create your account")
            check(!bottomNavExists())
        }
    }

    @Test
    fun bottomNavVisibleOnTabsHiddenOnArticleAndRestoredOnBack() {
        with(rule) {
            logInToHome()
            onNode(hasTestTag(BOTTOM_NAV_TAG)).assertIsDisplayed()

            tapTab("Learn")
            waitForText("Your blood pressure numbers, explained")
            onNode(hasTestTag(BOTTOM_NAV_TAG)).assertIsDisplayed()

            tap("Your blood pressure numbers, explained")
            waitForText("Medically reviewed")
            check(!bottomNavExists()) { "Article must hide the bottom nav" }

            Espresso.pressBack()
            waitForText("Your blood pressure numbers, explained")
            waitUntil(LONG) { bottomNavExists() }
            onNode(hasTestTag(BOTTOM_NAV_TAG)).assertIsDisplayed()
        }
    }

    @Test
    fun backFromHomeExitsTheApp() {
        with(rule) {
            logInToHome()
            try {
                Espresso.pressBack()
            } catch (_: NoActivityResumedException) {
                // Espresso reports "Pressed back and killed the app": exactly what we expect.
            }
            waitUntil(LONG) { activityRule.scenario.state == Lifecycle.State.DESTROYED }
        }
    }

    @Test
    fun backFromProfileStepOneAfterAuthExitsTheApp() {
        with(rule) {
            waitForText("Know your heart with ease")
            tap("Get started")
            waitForText("Skip"); tap("Skip")
            waitForText("Create your account")
            tap("Continue with Google") // mock sign-in -> finishAuth()
            waitForText("What should we call you?")

            // finishAuth() clears the whole back stack, so Profile is the root: Back exits.
            try {
                Espresso.pressBack()
            } catch (_: NoActivityResumedException) {
                // Espresso reports "Pressed back and killed the app": exactly what we expect.
            }
            waitUntil(LONG) { activityRule.scenario.state == Lifecycle.State.DESTROYED }
        }
    }

    @Test
    fun createAccountAndLogInRoundTripsDoNotStackDuplicates() {
        with(rule) {
            waitForText("Know your heart with ease")
            tap("Get started")
            waitForText("Skip"); tap("Skip")
            waitForText("Create your account")

            repeat(2) {
                tap("Log in"); waitForText("Welcome back")
                tap("Create account"); waitForText("Create your account")
            }

            // One Back must leave the auth screens entirely: no repeated Create account / Log in underneath.
            Espresso.pressBack()
            waitForGone("Create your account")
            check(onAllNodes(androidx.compose.ui.test.hasText("Welcome back")).fetchSemanticsNodes().isEmpty()) {
                "Back landed on a stale Log in screen"
            }
        }
    }
}
