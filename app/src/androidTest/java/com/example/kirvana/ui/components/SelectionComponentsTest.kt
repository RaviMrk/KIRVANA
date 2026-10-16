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
import androidx.compose.ui.test.assertTouchHeightIsEqualTo
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import org.junit.Assert.assertNotEquals
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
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

    @Test fun chip_exposesTabRole_and48dpTouchTarget_with40dpVisual() {
        rule.setContent { KirvanaTheme { KChip(label = "Nutrition", selected = false, onClick = {}) } }
        val node = rule.onNodeWithText("Nutrition")
        node.assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Tab))
        node.assertHeightIsEqualTo(40.dp)
        node.assertTouchHeightIsEqualTo(48.dp)
    }

    @Test fun radioRow_exposesRadioButtonRole() {
        rule.setContent { KirvanaTheme { RadioRow(label = "Female", selected = false, onClick = {}) } }
        rule.onNodeWithText("Female").assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton))
    }

    @Test fun progressAndBrand_exposeSingleNodeDescriptions() {
        rule.setContent {
            KirvanaTheme {
                Column {
                    ProfileStepper(currentStep = 2)
                    TourProgressBars(current = 0, count = 3)
                    Wordmark()
                }
            }
        }
        rule.onNodeWithContentDescription("Step 2 of 4: Age").assertIsDisplayed()
        rule.onNodeWithContentDescription("Step 1 of 3").assertIsDisplayed()
        rule.onNodeWithContentDescription("KIRVANA").assertIsDisplayed()
    }

    private fun skeletonPixel(animate: Boolean, advanceMs: Long): Int {
        rule.mainClock.autoAdvance = false
        rule.setContent {
            KirvanaTheme {
                SkeletonBlockImpl(
                    modifier = Modifier.testTag("skeleton").size(88.dp),
                    shape = com.example.kirvana.ui.theme.KShapes.Input,
                    animate = animate,
                )
            }
        }
        rule.mainClock.advanceTimeBy(advanceMs)
        val bmp = rule.onNodeWithTag("skeleton").captureToImage().toPixelMap()
        return bmp[bmp.width / 2, bmp.height / 2].toArgb()
    }

    @Test fun skeletonBlock_staticWhenAnimationsOff_isOpaqueAndUnchanging() {
        val first = skeletonPixel(animate = false, advanceMs = 0)
        val later = rule.run {
            mainClock.advanceTimeBy(600)
            val b = onNodeWithTag("skeleton").captureToImage().toPixelMap()
            b[b.width / 2, b.height / 2].toArgb()
        }
        assertEquals(first, later)
        assertEquals(com.example.kirvana.ui.theme.KColors.DisabledContainer.toArgb(), first)
    }

    @Test fun skeletonBlock_pulsesWhenAnimating() {
        val start = skeletonPixel(animate = true, advanceMs = 0)
        val mid = rule.run {
            mainClock.advanceTimeBy(600)
            val b = onNodeWithTag("skeleton").captureToImage().toPixelMap()
            b[b.width / 2, b.height / 2].toArgb()
        }
        assertNotEquals(start, mid)
    }

    @Test fun bottomNav_activePill_is64x32dp() {
        rule.setContent { KirvanaTheme { KBottomNav(current = MainTab.LEARN, onSelect = {}) } }
        val bmp = rule.onNodeWithText("Learn").assertIsDisplayed().let {
            rule.onRoot().captureToImage().toPixelMap()
        }
        val primary = com.example.kirvana.ui.theme.KColors.Primary.toArgb()
        val d = rule.density.density
        val isPrimary = { x: Int, y: Int -> bmp[x, y].toArgb() == primary }
        var minY = Int.MAX_VALUE
        for (y in 0 until bmp.height) for (x in 0 until bmp.width) if (isPrimary(x, y)) { minY = minOf(minY, y) }
        // Row through the pill centre: icon is white, but extent left..right is still the pill.
        val rowY = minY + (16 * d).toInt()
        val xs = (0 until bmp.width).filter { isPrimary(it, rowY) }
        val widthPx = xs.max() - xs.min() + 1
        // Column 46dp from the left edge is on the straight section (16-48dp) and right of the icon (20-44dp); walk up/down from the centre row.
        val colX = xs.min() + (46 * d).toInt()
        var top = rowY
        while (top > 0 && isPrimary(colX, top - 1)) top--
        var bottom = rowY
        while (bottom < bmp.height - 1 && isPrimary(colX, bottom + 1)) bottom++
        val heightPx = bottom - top + 1
        assertEquals(64 * d, widthPx.toFloat(), 2f)
        assertEquals(32 * d, heightPx.toFloat(), 2f)
    }
}
