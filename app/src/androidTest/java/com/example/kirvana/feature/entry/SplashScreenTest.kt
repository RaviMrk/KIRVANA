package com.example.kirvana.feature.entry

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SplashScreenTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun callsOnFinished_onlyAfter1500ms() {
        var finished = 0
        // EcgLine animates forever; with autoAdvance=false we control the clock ourselves.
        rule.mainClock.autoAdvance = false
        rule.setContent { KirvanaTheme { SplashScreen(onFinished = { finished++ }) } }

        rule.mainClock.advanceTimeBy(1_400)
        assertEquals(0, finished)

        rule.mainClock.advanceTimeBy(200)
        assertEquals(1, finished)

        // Never fires twice.
        rule.mainClock.advanceTimeBy(3_000)
        assertEquals(1, finished)
    }

    @Test
    fun showsBrandCopy_andHasNoTapTargets() {
        rule.mainClock.autoAdvance = false
        rule.setContent { KirvanaTheme { SplashScreen(onFinished = {}) } }

        rule.onNodeWithText("KIRVANA").assertIsDisplayed()
        rule.onNodeWithText("Know your heart before it speaks.").assertIsDisplayed()
        rule.onNodeWithText("Private, secure, HIPAA compliant").assertIsDisplayed()
        rule.onAllNodes(hasClickAction()).assertCountEquals(0)
    }
}
