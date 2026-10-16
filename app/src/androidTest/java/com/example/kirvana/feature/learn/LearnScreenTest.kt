package com.example.kirvana.feature.learn

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.kirvana.data.content.MockContent
import com.example.kirvana.data.model.Category
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class LearnScreenTest {

    @get:Rule val composeRule = createComposeRule()

    private val featured = MockContent.items.first { it.featured }

    @Test
    fun emptySearch_clearSearchButton_restoresList() {
        composeRule.setContent {
            KirvanaTheme {
                var query by remember { mutableStateOf("potassium smoothie") }
                val state = if (query.isBlank()) LearnUiState.Content(featured, emptyList())
                else LearnUiState.Empty(query, Category.ALL)
                LearnScreen(
                    query = query, category = Category.ALL, uiState = state,
                    onQueryChange = { query = it }, onCategorySelect = {},
                    onClearSearch = { query = "" }, onOpen = {},
                )
            }
        }

        composeRule.onNodeWithText("No results for \"potassium smoothie\"").assertIsDisplayed()
        composeRule.onNodeWithText("Try one word, like \"potassium\", or check the spelling.").assertIsDisplayed()

        composeRule.onNodeWithText("Clear search").performClick()

        composeRule.onNodeWithText("No results for \"potassium smoothie\"").assertDoesNotExist()
        composeRule.onNodeWithText(featured.title).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist() // trailing ✕ hidden when empty
    }

    @Test
    fun emptyCategory_showAll_selectsAll() {
        var selected: Category? = null
        composeRule.setContent {
            KirvanaTheme {
                LearnScreen(
                    query = "", category = Category.MENTAL_WELLBEING,
                    uiState = LearnUiState.Empty("", Category.MENTAL_WELLBEING),
                    onQueryChange = {}, onCategorySelect = { selected = it },
                    onClearSearch = {}, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithText("No videos here yet").assertIsDisplayed()
        composeRule.onNodeWithText("Show all").performClick()
        assertEquals(Category.ALL, selected)
    }

    @Test
    fun loading_isAnnouncedAsLoadingArticles() {
        composeRule.setContent {
            KirvanaTheme {
                LearnScreen(
                    query = "", category = Category.ALL, uiState = LearnUiState.Loading,
                    onQueryChange = {}, onCategorySelect = {}, onClearSearch = {}, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("Loading articles").assertExists()
    }

    @Test
    fun trailingClearIcon_clearsQuery() {
        composeRule.setContent {
            KirvanaTheme {
                var query by remember { mutableStateOf("potassium") }
                LearnScreen(
                    query = query, category = Category.ALL,
                    uiState = LearnUiState.Content(null, MockContent.items.filter { it.id == "potassium-foods" }),
                    onQueryChange = { query = it }, onCategorySelect = {},
                    onClearSearch = { query = "" }, onOpen = {},
                )
            }
        }
        composeRule.onNodeWithContentDescription("Clear search").performClick()
        composeRule.onNodeWithContentDescription("Clear search").assertDoesNotExist()
    }
}
