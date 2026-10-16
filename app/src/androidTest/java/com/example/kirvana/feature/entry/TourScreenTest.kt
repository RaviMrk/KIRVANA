package com.example.kirvana.feature.entry

import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.espresso.Espresso
import androidx.lifecycle.SavedStateHandle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TourScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private var skipped = 0
    private var done = 0

    private fun launch() {
        rule.setContent {
            KirvanaTheme {
                TourRoute(
                    onSkip = { skipped++ },
                    onDone = { done++ },
                    viewModel = remember { OnboardingViewModel(SavedStateHandle()) },
                )
            }
        }
    }

    @Test
    fun firstSlide_showsCounterSkip_andNoBack() {
        launch()
        rule.onNodeWithText("1 of 3").assertIsDisplayed()
        rule.onNodeWithText("Understand your risk").assertIsDisplayed()
        rule.onNodeWithText("Skip").assertIsDisplayed()
        rule.onNodeWithText("Next").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").assertDoesNotExist()
    }

    @Test
    fun next_advancesTo2of3_andShowsBack() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("2 of 3").assertIsDisplayed()
        rule.onNodeWithText("Talk to a cardiologist").assertIsDisplayed()
        rule.onNodeWithContentDescription("Back").assertIsDisplayed()
    }

    @Test
    fun back_returnsToPreviousSlide() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithContentDescription("Back").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("1 of 3").assertIsDisplayed()
        rule.onNodeWithText("Understand your risk").assertIsDisplayed()
    }

    @Test
    fun skip_isAbsentOnLastSlide() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("3 of 3").assertIsDisplayed()
        rule.onNodeWithText("Build a daily heart habit").assertIsDisplayed()
        rule.onNodeWithText("Skip").assertDoesNotExist()
    }

    @Test
    fun getStarted_onLastSlide_firesOnDone() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("Get started").performClick()
        assertEquals(1, done)
        assertEquals(0, skipped)
    }

    @Test
    fun skip_firesOnSkip() {
        launch()
        rule.onNodeWithText("Skip").performClick()
        assertEquals(1, skipped)
        assertEquals(0, done)
    }

    @Test
    fun swipeLeft_advancesCounter() {
        launch()
        rule.onNodeWithTag(TOUR_PAGER_TAG).performTouchInput { swipeLeft() }
        rule.waitForIdle()
        rule.onNodeWithText("2 of 3").assertIsDisplayed()
    }

    @Test
    fun systemBack_stepsFromSlide2ToSlide1() {
        launch()
        rule.onNodeWithText("Next").performClick()
        rule.waitForIdle()
        rule.onNodeWithText("2 of 3").assertIsDisplayed()
        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("1 of 3").assertIsDisplayed()
        rule.onNodeWithText("Understand your risk").assertIsDisplayed()
    }

    @Test
    fun dragBackDuringNextAnimation_keepsCounterInSyncWithVisibleSlide() {
        launch()
        rule.mainClock.autoAdvance = false
        rule.onNodeWithText("Next").performClick()
        rule.mainClock.advanceTimeByFrame()
        rule.mainClock.advanceTimeBy(80)
        rule.onNodeWithTag(TOUR_PAGER_TAG).performTouchInput { swipeRight() }
        rule.mainClock.autoAdvance = true
        rule.waitForIdle()
        // Whichever slide the pager settled on, the counter, title and Back arrow must agree with it.
        val onFirst = rule.onAllNodesWithText("Understand your risk").fetchSemanticsNodes().isNotEmpty()
        if (onFirst) {
            rule.onNodeWithText("1 of 3").assertIsDisplayed()
            rule.onNodeWithContentDescription("Back").assertDoesNotExist()
        } else {
            rule.onNodeWithText("2 of 3").assertIsDisplayed()
            rule.onNodeWithText("Talk to a cardiologist").assertIsDisplayed()
        }
    }
}
