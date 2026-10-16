package com.example.kirvana.e2e

import androidx.compose.ui.test.ComposeTimeoutException
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.AndroidComposeTestRule
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.printToString
import com.example.kirvana.navigation.BOTTOM_NAV_TAG

const val LONG = 5_000L

typealias E2eRule = AndroidComposeTestRule<*, *>

fun E2eRule.waitForText(text: String, substring: Boolean = false) {
    try {
        waitUntil(LONG) { onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isNotEmpty() }
    } catch (e: ComposeTimeoutException) {
        // Name what was missing and what the screen actually showed.
        throw AssertionError("Text \"$text\" never appeared. Screen:\n${onRoot().printToString(maxDepth = 12)}", e)
    }
}

fun E2eRule.waitForDescription(description: String) =
    waitUntil(LONG) { onAllNodesWithContentDescription(description).fetchSemanticsNodes().isNotEmpty() }

fun E2eRule.waitForGone(text: String, substring: Boolean = false) =
    waitUntil(LONG) { onAllNodesWithText(text, substring = substring).fetchSemanticsNodes().isEmpty() }

/** Waits for [text], scrolls it into view only if it sits in a scroll container, then clicks it. */
fun E2eRule.tap(text: String) {
    waitForText(text)
    val node = onNodeWithText(text)
    // performScrollTo() throws when the node has no scrollable ancestor (fixed screens).
    runCatching { node.performScrollTo() }
    node.performClick()
}

/** A KTextField (or any labelled field): found by its content description, never by the hidden label text. */
fun fieldMatcher(label: String): SemanticsMatcher =
    hasContentDescription(label) and hasSetTextAction()

fun E2eRule.typeInto(label: String, value: String) {
    waitUntil(LONG) { onAllNodes(fieldMatcher(label)).fetchSemanticsNodes().isNotEmpty() }
    // SessionStore keeps the email/phone for the whole process, so a field can start pre-filled by an
    // earlier test. Replace instead of append.
    onNode(fieldMatcher(label)).performTextReplacement(value)
}

/** The 6-box OTP input: one text field described as "Verification code, N of 6 digits entered". */
fun otpMatcher(): SemanticsMatcher =
    hasContentDescription("Verification code", substring = true) and hasSetTextAction()

fun E2eRule.typeOtp(code: String) {
    waitUntil(LONG) { onAllNodes(otpMatcher()).fetchSemanticsNodes().isNotEmpty() }
    onNode(otpMatcher()).performTextInput(code)
}

fun bottomNavTab(label: String): SemanticsMatcher =
    hasText(label) and hasAnyAncestor(hasTestTag(BOTTOM_NAV_TAG))

fun E2eRule.tapTab(label: String) {
    waitUntil(LONG) { onAllNodes(bottomNavTab(label)).fetchSemanticsNodes().isNotEmpty() }
    onNode(bottomNavTab(label)).performClick()
}

fun E2eRule.bottomNavExists(): Boolean =
    onAllNodes(hasTestTag(BOTTOM_NAV_TAG)).fetchSemanticsNodes().isNotEmpty()

/** Welcome → Log in → Home (any email-shaped address and non-empty password work in the mock). */
fun E2eRule.logInToHome() {
    tap("Have an account? Log in")
    waitForText("Welcome back")
    typeInto("Email", "margaret.ellis@gmail.com")
    typeInto("Password", "anything")
    tap("Log in")
    waitForText("Home is coming soon.")
}
