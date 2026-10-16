package com.example.kirvana.feature.learn

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ArticleScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val article = MockContent.articles.getValue("bp-explained")

    @Test
    fun bookmark_showsSavedSnackbar_andUndoUnsaves() {
        composeRule.setContent {
            KirvanaTheme {
                val host = remember { SnackbarHostState() }
                var saved by remember { mutableStateOf(false) }
                Box {
                    ArticleScreen(
                        state = ArticleUiState(article = article, bookmarked = saved),
                        onBack = {},
                        onToggleBookmark = { saved = !saved },
                        onUndoBookmark = { saved = false },
                        onTextSizeChange = {},
                        onOpen = {},
                        onShare = {},
                        snackbarHostState = host,
                    )
                    SnackbarHost(host, Modifier.align(Alignment.BottomCenter))
                }
            }
        }

        composeRule.onNodeWithContentDescription("Save").performClick()

        composeRule.onNodeWithText("Saved to your list").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Saved").assertExists()

        composeRule.onNodeWithText("Undo").performClick()
        composeRule.onNodeWithContentDescription("Save").assertExists()
    }

    @Test
    fun textSizeSheet_appliesSelectionLive() {
        var picked: TextSize? = null
        composeRule.setContent {
            KirvanaTheme {
                ArticleScreen(
                    state = ArticleUiState(article = article),
                    onBack = {}, onToggleBookmark = {}, onUndoBookmark = {},
                    onTextSizeChange = { picked = it }, onOpen = {}, onShare = {},
                    snackbarHostState = remember { SnackbarHostState() },
                )
            }
        }

        composeRule.onNodeWithContentDescription("Text size").performClick()
        composeRule.onNodeWithText("Applies to all articles. Adds to your phone's own text size setting.").assertIsDisplayed()
        composeRule.onNodeWithText("Large").performClick()
        assertEquals(TextSize.LARGE, picked)
    }
}
