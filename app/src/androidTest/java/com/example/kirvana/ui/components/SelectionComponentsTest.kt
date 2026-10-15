package com.example.kirvana.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class SelectionComponentsTest {

    @get:Rule val rule = createComposeRule()

    private val categories = listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing")

    @Test fun chipRow_reportsSelection_andExposesSelectedState() {
        var picked: String? = null
        rule.setContent {
            KirvanaTheme {
                var selected by remember { mutableStateOf("All") }
                ChipRow(labels = categories, selected = selected, onSelect = { picked = it; selected = it })
            }
        }
        rule.onNodeWithText("All").assertIsSelected()
        rule.onNodeWithText("Nutrition").assertIsNotSelected().performClick()
        assertEquals("Nutrition", picked)
        rule.onNodeWithText("Nutrition").assertIsSelected()
        rule.onNodeWithText("All").assertIsNotSelected()
    }

    @Test fun selectionTile_exposesSelectedState_andRadioRole() {
        var clicked = ""
        rule.setContent {
            KirvanaTheme {
                Column(Modifier.selectableGroup()) {
                    SelectionTile(label = "60–69", selected = true, onClick = { clicked = "60–69" })
                    SelectionTile(label = "Under 40", selected = false, onClick = { clicked = "Under 40" })
                }
            }
        }
        rule.onNodeWithText("60–69")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
        rule.onNodeWithText("Under 40").assertIsNotSelected().performClick()
        assertEquals("Under 40", clicked)
    }

    @Test fun radioRow_exposesSelectedState() {
        rule.setContent {
            KirvanaTheme {
                Column(Modifier.selectableGroup()) {
                    RadioRow(label = "Female", selected = true, onClick = {})
                    RadioRow(label = "Español · Spanish", selected = false, onClick = {}, bordered = false)
                }
            }
        }
        rule.onNodeWithText("Female").assertIsSelected()
        rule.onNodeWithText("Español · Spanish").assertIsNotSelected()
    }

    @Test fun bottomNav_selectedTabSemantics_andLabelsVisible() {
        var picked: MainTab? = null
        rule.setContent {
            KirvanaTheme { KBottomNav(current = MainTab.LEARN, onSelect = { picked = it }) }
        }
        listOf("Home", "Check", "Learn", "Account").forEach { rule.onNodeWithText(it).assertIsDisplayed() }
        rule.onNodeWithText("Learn")
            .assertIsSelected()
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        rule.onNodeWithText("Home").assertIsNotSelected()
        rule.onNodeWithText("Check").assertIsNotSelected().performClick()
        assertEquals(MainTab.CHECK, picked)
    }

    @Test fun skeletonBlock_rendersWhenAnimationsDisabled() {
        rule.setContent {
            KirvanaTheme {
                SkeletonBlockImpl(
                    modifier = Modifier.testTag("skeleton").size(width = 120.dp, height = 18.dp),
                    shape = com.example.kirvana.ui.theme.KShapes.Input,
                    animate = false,
                )
            }
        }
        rule.onNodeWithTag("skeleton")
            .assertIsDisplayed()
            .assertWidthIsEqualTo(120.dp)
            .assertHeightIsEqualTo(18.dp)
    }

    @Test fun skeletonBlock_rendersWhenAnimating() {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            KirvanaTheme {
                SkeletonBlockImpl(
                    modifier = Modifier.testTag("skeleton").size(88.dp),
                    shape = com.example.kirvana.ui.theme.KShapes.Input,
                    animate = true,
                )
            }
        }
        rule.mainClock.advanceTimeBy(600)
        rule.onNodeWithTag("skeleton").assertIsDisplayed()
    }
}
