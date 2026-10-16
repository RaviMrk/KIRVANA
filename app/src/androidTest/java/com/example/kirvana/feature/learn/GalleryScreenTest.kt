package com.example.kirvana.feature.learn

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Rule
import org.junit.Test

class GalleryScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val gallery = MockContent.galleries.getValue("heart-meals")

    private fun setScreen(initialPage: Int = 0) {
        composeRule.setContent {
            KirvanaTheme {
                GalleryScreen(
                    state = GalleryUiState(gallery = gallery),
                    onBack = {}, onToggleBookmark = {}, onUndoBookmark = {}, onShare = {},
                    initialPage = initialPage,
                    snackbarHostState = remember { SnackbarHostState() },
                )
            }
        }
    }

    @Test
    fun nextButton_updatesPositionTitle() {
        setScreen()
        composeRule.onNodeWithText("Image 1 of 8").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Next image").performClick()

        composeRule.onNodeWithText("Image 2 of 8").assertIsDisplayed()
    }

    @Test
    fun previousButton_isDisabledOnFirstImage() {
        setScreen()
        composeRule.onNodeWithContentDescription("Previous image").assertIsNotEnabled()
        composeRule.onNodeWithContentDescription("Next image").assertIsEnabled()
    }

    @Test
    fun nextButton_isDisabledOnLastImage() {
        setScreen(initialPage = 7)
        composeRule.onNodeWithText("Image 8 of 8").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Next image").assertIsNotEnabled()
    }

    @Test
    fun captionBlock_showsCurrentImageCopy() {
        setScreen(initialPage = 2)
        composeRule.onNodeWithText("Image 3 of 8").assertIsDisplayed()
        composeRule.onNodeWithText("Breakfast: oats with berries").assertIsDisplayed()
        composeRule.onNodeWithText("Gallery · A week of heart-healthy meals").assertIsDisplayed()
    }
}
