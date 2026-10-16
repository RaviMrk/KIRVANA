package com.example.kirvana.feature.profile

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.Density
import androidx.test.espresso.Espresso
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex.FEMALE
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun vmOnAgeStep() = ProfileViewModel(SessionStore(), AppLanguage.EN).apply {
        onFirstNameChange("Margaret")
        onLastNameChange("Ellis")
        check(next())
    }

    @Test
    fun ageGrid_selectTileThenContinue_movesToSexStep() {
        val vm = vmOnAgeStep()
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) } }

        rule.onNodeWithText("What's your age range?").assertIsDisplayed()
        rule.onNodeWithText("Choose your age range to continue.").assertIsDisplayed()
        rule.onNodeWithText("Continue").assertIsNotEnabled()

        rule.onNodeWithText("60–69").performClick()
        rule.onNodeWithText("60–69").assertIsSelected()
        rule.onNodeWithText("Choose your age range to continue.").assertDoesNotExist()

        rule.onNodeWithText("Continue").assertIsEnabled().performClick()
        rule.onNodeWithText("What sex were you assigned at birth?").assertIsDisplayed()
        assertEquals(AgeRange.AGE_60_69, vm.state.value.ageRange)
    }

    @Test
    fun ageGrid_defaultFontScale_usesTwoColumns() {
        val vm = vmOnAgeStep()
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) } }
        val first = rule.onNodeWithText("Under 40").getUnclippedBoundsInRoot()
        val second = rule.onNodeWithText("40–49").getUnclippedBoundsInRoot()
        assertNotEquals(first.left, second.left)
        assertEquals(first.top, second.top)
    }

    @Test
    fun ageGrid_doubleFontScale_fallsBackToOneColumn() {
        val vm = vmOnAgeStep()
        rule.setContent {
            val base = LocalDensity.current
            CompositionLocalProvider(LocalDensity provides Density(base.density, fontScale = 2f)) {
                KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}) }
            }
        }
        val first = rule.onNodeWithText("Under 40").getUnclippedBoundsInRoot()
        val second = rule.onNodeWithText("40–49").getUnclippedBoundsInRoot()
        assertEquals(first.left, second.left)
        assertTrue(second.top > first.top)
    }

    @Test
    fun backOnFirstStep_callsOnExit() {
        val vm = ProfileViewModel(SessionStore(), AppLanguage.EN)
        var exited = false
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = { exited = true }, onFinished = {}) } }
        rule.onNodeWithContentDescription("Back").performClick()
        assertTrue(exited)
    }

    @Test
    fun systemBack_stepsBackKeepingAnswers_thenExitsFromFirstStep() {
        val vm = vmOnAgeStep().apply {
            onAgeSelect(AgeRange.AGE_60_69)
            check(next())
            onSexSelect(FEMALE)
        }
        assertEquals(3, vm.state.value.step)
        var exited = false
        rule.setContent { KirvanaTheme { ProfileRoute(vm = vm, onExit = { exited = true }, onFinished = {}) } }
        rule.onNodeWithText("What sex were you assigned at birth?").assertIsDisplayed()

        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("What's your age range?").assertIsDisplayed()
        rule.onNodeWithText("60–69").assertIsSelected()
        assertFalse(exited)

        Espresso.pressBack()
        rule.waitForIdle()
        rule.onNodeWithText("What should we call you?").assertIsDisplayed()
        rule.onNode(hasContentDescription("First name") and hasSetTextAction()).assertTextContains("Margaret")
        rule.onNode(hasContentDescription("Last name") and hasSetTextAction()).assertTextContains("Ellis")
        assertFalse(exited)

        Espresso.pressBack()
        rule.waitForIdle()
        assertTrue(exited)
    }

    @Test
    fun topBarBackArrow_hiddenOnStepOneWhenRoot_shownOnStepTwo() {
        val vm = ProfileViewModel(SessionStore(), AppLanguage.EN)
        rule.setContent {
            KirvanaTheme { ProfileRoute(vm = vm, onExit = {}, onFinished = {}, canExitFromTopBar = false) }
        }
        rule.onNodeWithContentDescription("Back").assertDoesNotExist()

        vm.onFirstNameChange("Margaret")
        vm.onLastNameChange("Ellis")
        rule.runOnIdle { check(vm.next()) }
        rule.onNodeWithContentDescription("Back").assertExists()
    }
}
