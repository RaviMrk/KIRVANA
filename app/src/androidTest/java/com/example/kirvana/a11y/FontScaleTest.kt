package com.example.kirvana.a11y

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.example.kirvana.feature.profile.ProfileUiState
import com.example.kirvana.ui.components.ProfileStepper
import org.junit.Assert.assertEquals
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.session.SessionStore
import com.example.kirvana.feature.auth.AuthUiState
import com.example.kirvana.feature.auth.EmailSignUpScreen
import com.example.kirvana.feature.auth.PhoneScreen
import com.example.kirvana.feature.entry.WelcomeScreen
import com.example.kirvana.feature.learn.LearnScreen
import com.example.kirvana.feature.learn.LearnUiState
import com.example.kirvana.feature.permissions.ConsentScreen
import com.example.kirvana.feature.permissions.ConsentUiState
import com.example.kirvana.feature.profile.ProfileScreen
import com.example.kirvana.feature.profile.ProfileViewModel
import com.example.kirvana.ui.theme.KirvanaTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/** Task 24: 200% font scale and TalkBack semantics, verified through the Compose semantics tree. */
class FontScaleTest {
    @get:Rule val rule = createComposeRule()

    private fun setScaled(scale: Float, content: @Composable () -> Unit) = rule.setContent {
        val d = LocalDensity.current
        CompositionLocalProvider(LocalDensity provides Density(d.density, fontScale = scale)) {
            KirvanaTheme { content() }
        }
    }

    /** Every node with a click action must carry text or a content description (after merging). */
    private fun assertEveryClickableIsLabelled() {
        val unlabelled = rule.onAllNodes(hasClickAction()).fetchSemanticsNodes().filter { node ->
            val cd = node.config.getOrNull(SemanticsProperties.ContentDescription).orEmpty()
            val text = node.config.getOrNull(SemanticsProperties.Text).orEmpty()
            cd.isEmpty() && text.isEmpty()
        }
        assertTrue("Clickable nodes without text or contentDescription: ${unlabelled.map { it.id }}", unlabelled.isEmpty())
    }

    @Test fun welcome_at200percent_primaryCtaStillReachable() {
        setScaled(2f) { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
        rule.onNodeWithText("Get started").assertIsDisplayed().assertHasClickAction()
        rule.onNodeWithText("Check your risk").performScrollTo().assertIsDisplayed()
        rule.onNodeWithText("See a doctor").performScrollTo().assertIsDisplayed()
    }

    @Test fun welcome_everyClickableHasTextOrDescription() {
        setScaled(1f) { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
        assertEveryClickableIsLabelled()
    }

    @Test fun emailSignUp_at200percent_ctaReachableAndLabelled() {
        setScaled(2f) {
            EmailSignUpScreen(
                state = AuthUiState(),
                onBack = {},
                onEmailChange = {}, onEmailBlur = {},
                onPasswordChange = {}, onCreateAccount = {},
            )
        }
        rule.onNodeWithText("Create account").assertIsDisplayed()
        assertEveryClickableIsLabelled()
    }

    @Test fun profile_at200percent_ctaReachableAndLabelled() {
        val vm = ProfileViewModel(SessionStore(), AppLanguage.EN)
        setScaled(2f) {
            ProfileScreen(
                state = vm.state.collectAsState().value,
                onBack = {}, onFirstNameChange = {}, onLastNameChange = {}, onNicknameChange = {},
                onAgeSelect = {}, onSexSelect = {}, onLanguageSelect = {}, onContinue = {},
            )
        }
        rule.onNodeWithText("Continue").assertIsDisplayed()
        assertEveryClickableIsLabelled()
    }

    @Test fun phone_visibleLabelHiddenFromTalkBack_fieldAnnouncedOnce() {
        setScaled(1f) {
            PhoneScreen(
                state = AuthUiState(),
                pickerOpen = false, countryQuery = "",
                onBack = {}, onPhoneChange = {}, onOpenCountryPicker = {}, onCountryQueryChange = {},
                onCountrySelected = {}, onDismissCountryPicker = {}, onSendCode = {},
            )
        }
        // Only the field itself carries "Mobile number"; the visible label text is not in the tree.
        rule.onNode(hasContentDescription("Mobile number") and hasSetTextAction()).assertIsDisplayed()
        val withText = rule.onAllNodes(hasText("Mobile number")).fetchSemanticsNodes()
        assertTrue("Visible label should be cleared from semantics", withText.isEmpty())
    }

    @Test fun consent_at200percent_switchRowMergedAndTitlesAreHeadings() {
        setScaled(2f) {
            ConsentScreen(
                state = ConsentUiState(),
                onBack = {}, onHipaaChange = {}, onTipsChange = {}, onResearchChange = {},
                onLearnMore = {}, onContinue = {},
            )
        }
        // One merged node: "Personalised tips" + "Optional · Off" read as a single switch row.
        rule.onNode(
            hasText("Personalised tips") and hasText("Optional · Off") and
                SemanticsMatcher.keyIsDefined(SemanticsProperties.Role),
        ).performScrollTo().assertIsDisplayed()
        // Every card title is a heading.
        listOf("HIPAA Authorization", "Personalised tips").forEach { title ->
            rule.onAllNodes(hasText(title, substring = true)).fetchSemanticsNodes().let { nodes ->
                assertTrue(
                    "$title should be (or be inside) a heading",
                    nodes.any { SemanticsProperties.Heading in it.config },
                )
            }
        }
        rule.onNodeWithText("Continue").assertIsDisplayed()
        assertEveryClickableIsLabelled()
    }

    @Test fun learnLoading_announcedAsSingleNode() {
        setScaled(1f) {
            LearnScreen(
                query = "", category = Category.ALL, uiState = LearnUiState.Loading,
                onQueryChange = {}, onCategorySelect = {}, onClearSearch = {}, onOpen = {},
            )
        }
        rule.onNodeWithContentDescription("Loading articles").assertIsDisplayed()
        assertEveryClickableIsLabelled()
    }

    @Test fun stepper_at200percent_showsCompactLineNotColumnLabels() {
        setScaled(2f) { ProfileStepper(currentStep = 2) }
        rule.onNodeWithText("Step 2 of 4 \u00B7 Age", useUnmergedTree = true).assertIsDisplayed()
        listOf("Name", "Age", "Sex", "Language").forEach {
            rule.onAllNodesWithText(it, useUnmergedTree = true).assertCountEquals(0)
        }
        // TalkBack still hears one node.
        rule.onNodeWithContentDescription("Step 2 of 4: Age").assertIsDisplayed()
    }

    @Test fun stepper_at100percent_showsColumnLabels() {
        setScaled(1f) { ProfileStepper(currentStep = 2) }
        listOf("Name", "Age", "Sex", "Language").forEach {
            rule.onNodeWithText(it, useUnmergedTree = true).assertIsDisplayed()
        }
        rule.onAllNodesWithText("Step 2 of 4 \u00B7 Age", useUnmergedTree = true).assertCountEquals(0)
        rule.onNodeWithContentDescription("Step 2 of 4: Age").assertIsDisplayed()
    }

    @Test fun ageTiles_at200percent_areOneColumn() {
        setScaled(2f) {
            ProfileScreen(
                state = ProfileUiState(step = 2),
                onBack = {}, onFirstNameChange = {}, onLastNameChange = {}, onNicknameChange = {},
                onAgeSelect = {}, onSexSelect = {}, onLanguageSelect = {}, onContinue = {},
            )
        }
        val a = rule.onNodeWithText("Under 40").getUnclippedBoundsInRoot()
        val b = rule.onNodeWithText("40\u201349").getUnclippedBoundsInRoot()
        val width = b.right - b.left
        assertEquals("tiles share a left edge", a.left, b.left)
        assertTrue("tile spans most of the screen width (was $width)", width > 200.dp)
        assertTrue("second tile sits below the first", b.top >= a.bottom)
    }
}
