package com.example.kirvana.e2e

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.example.kirvana.MainActivity
import com.example.kirvana.data.auth.MockAuthRepository
import com.example.kirvana.navigation.BOTTOM_NAV_TAG
import org.junit.Rule
import org.junit.Test

class OnboardingFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    @Test
    fun phonePath_reachesHomeWithBottomNav() {
        with(rule) {
            // Splash (1.5s) -> Welcome
            waitForText("Know your heart with ease")
            tap("Get started")
            waitForText("Understand your risk"); tap("Next")
            waitForText("Talk to a cardiologist"); tap("Next")
            waitForText("Build a daily heart habit"); tap("Get started")

            waitForText("Create your account"); tap("Continue with phone")
            waitForText("What's your phone number?")
            typeInto("Mobile number", "5550123456")
            onNodeWithText("(555) 012-3456", substring = true).assertExists()
            tap("Send code")

            // OTP: wrong code first, then the right one.
            waitForText("Enter the 6-digit code")
            typeOtp("482190")
            tap("Verify")
            waitForText("You have 2 tries left", substring = true)
            tap("Try again")
            typeOtp(MockAuthRepository.MOCK_CODE)
            tap("Verify")
            waitForText("Phone number confirmed")
            tap("Continue")

            // Profile x4
            waitForText("What should we call you?")
            typeInto("First name", "Margaret")
            typeInto("Last name", "Ellis")
            typeInto("Nickname (optional)", "Maggie")
            tap("Continue")
            waitForText("What's your age range?"); tap("60–69"); tap("Continue")
            waitForText("What sex were you assigned at birth?"); tap("Female"); tap("Continue")
            waitForText("Which language do you prefer?"); tap("English"); tap("Finish profile")

            // Permissions: the "Not now" / "Maybe later" paths never raise a system dialog.
            waitForText("Find heart care near you"); tap("Not now")
            waitForText("You decide how your data is used. Change this anytime.")
            onNodeWithText("Continue").assertIsNotEnabled()
            tap("I agree"); tap("Continue")
            waitForText("Never miss what matters"); tap("Maybe later")
            waitForText("You're all set, Maggie"); tap("Go to Home")

            waitForText("Home is coming soon.")
            onNode(hasTestTag(BOTTOM_NAV_TAG)).assertIsDisplayed()
            onNode(bottomNavTab("Home")).assertIsDisplayed()
            onNode(bottomNavTab("Check")).assertIsDisplayed()
            onNode(bottomNavTab("Learn")).assertIsDisplayed()
            onNode(bottomNavTab("Account")).assertIsDisplayed()
        }
    }

    @Test
    fun emailPath_reachesProfile() {
        with(rule) {
            waitForText("Know your heart with ease")
            tap("Get started")
            waitForText("Skip"); tap("Skip")
            waitForText("Create your account"); tap("Continue with email")
            waitForText("Sign up with email")
            typeInto("Email", "margaret.ellis@gmail.com")
            typeInto("Password", "Sunrise#2026")
            waitForText("All 4 needs met")
            tap("Create account")
            waitForText("Check your email for a code")
            waitForText("Not in your inbox? Check your Spam or Promotions folder.")
            typeOtp(MockAuthRepository.MOCK_CODE)
            tap("Verify")
            waitForText("Email confirmed"); tap("Continue")
            waitForText("What should we call you?")
        }
    }
}
