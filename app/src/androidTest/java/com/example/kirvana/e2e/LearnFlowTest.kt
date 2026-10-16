package com.example.kirvana.e2e

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.hasSetTextAction
import androidx.test.espresso.Espresso.pressBack
import com.example.kirvana.MainActivity
import org.junit.Rule
import org.junit.Test

class LearnFlowTest {
    @get:Rule
    val rule = createAndroidComposeRule<MainActivity>()

    /** Learn-specific back signal: a Learn list item, not the (ambiguous) "Learn" label. */
    private fun waitForLearnList() = rule.waitForText("Your blood pressure numbers, explained")

    private fun goToLearn() {
        with(rule) {
            logInToHome()
            tapTab("Learn")
            waitForText("Your blood pressure numbers, explained")
        }
    }

    @Test
    fun article_bookmark_showsSnackbar_andHidesBottomNav() {
        goToLearn()
        with(rule) {
            tap("Your blood pressure numbers, explained")
            waitForText("Medically reviewed")
            check(!bottomNavExists()) { "Bottom nav must be hidden on the article" }
            // Bookmarks live for the whole process: undo a save left behind by another test.
            if (onAllNodesWithContentDescription("Saved").fetchSemanticsNodes().isNotEmpty()) {
                onNodeWithContentDescription("Saved").performClick()
                waitForDescription("Save")
                // Snackbars queue: let any earlier one finish before the one under test.
                waitForGone("Saved to your list")
            }
            onNodeWithContentDescription("Save").performClick()
            waitForText("Saved to your list")
            waitForDescription("Saved") // the action itself flipped to its saved state
            pressBack()
            waitForLearnList()
            waitUntil(LONG) { bottomNavExists() }
        }
    }

    @Test
    fun emptySearch_thenClear() {
        goToLearn()
        with(rule) {
            onNode(hasContentDescription("Search articles and videos") and hasSetTextAction())
                .performTextInput("potassium smoothie")
            waitForText("No results for \"potassium smoothie\"")
            onNodeWithContentDescription("Clear search").performClick()
            waitForText("Your blood pressure numbers, explained")
        }
    }

    @Test
    fun video_and_gallery_open() {
        goToLearn()
        with(rule) {
            tap("5 gentle exercises for a stronger heart")
            waitForText("CC on"); tap("CC on"); waitForText("CC off")
            pressBack()
            waitForLearnList()
            tap("Nutrition")
            tap("A week of heart-healthy meals")
            waitForText("Image 1 of 8")
            onNodeWithContentDescription("Next image").performClick()
            waitForText("Image 2 of 8")
        }
    }

    @Test
    fun relatedArticle_opensThatArticle_andBackReturnsToFirst() {
        goToLearn()
        with(rule) {
            tap("Your blood pressure numbers, explained")
            waitForText("Medically reviewed")
            // Related cards sit in a lazy list: scroll the list to the node before tapping it.
            onNode(androidx.compose.ui.test.hasScrollAction())
                .performScrollToNode(androidx.compose.ui.test.hasText("How to take your blood pressure at home"))
            onNodeWithText("How to take your blood pressure at home").performClick()
            // The new article opens at its top: its title is the heading and the first article's is gone.
            waitUntil(LONG) { onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes().size == 1 }
            onNode(androidx.compose.ui.test.hasScrollAction()).performScrollToIndex(0)
            waitForText("How to take your blood pressure at home")
            waitForGone("Your blood pressure numbers, explained")
            pressBack()
            // Wait for the transition to settle to a single scrollable (the first article's list).
            waitUntil(LONG) { onAllNodes(androidx.compose.ui.test.hasScrollAction()).fetchSemanticsNodes().size == 1 }
            onNode(androidx.compose.ui.test.hasScrollAction()).performScrollToIndex(0)
            waitForText("Your blood pressure numbers, explained")
            waitForGone("How to take your blood pressure at home")
        }
    }
}
