package com.example.kirvana.feature.profile

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.data.model.AgeRange
import com.example.kirvana.data.model.AppLanguage
import com.example.kirvana.data.model.Sex
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ProfileStepper
import com.example.kirvana.ui.components.RadioRow
import com.example.kirvana.ui.components.SelectionTile
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

/** Connects [ProfileViewModel] to the stateless [ProfileScreen]. The system Back key steps back while step > 1. */
@Composable
internal fun ProfileRoute(
    vm: ProfileViewModel,
    onExit: () -> Unit,
    onFinished: () -> Unit,
    /** False when Profile is the back-stack root: step 1 then has no Up arrow (system Back still exits). */
    canExitFromTopBar: Boolean = true,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    BackHandler { if (!vm.back()) onExit() }
    ProfileScreen(
        state = state,
        onBack = if (state.step == 1 && !canExitFromTopBar) null else ({ if (!vm.back()) onExit() }),
        onFirstNameChange = vm::onFirstNameChange,
        onLastNameChange = vm::onLastNameChange,
        onNicknameChange = vm::onNicknameChange,
        onAgeSelect = vm::onAgeSelect,
        onSexSelect = vm::onSexSelect,
        onLanguageSelect = vm::onLanguageSelect,
        onContinue = {
            if (state.isLastStep) {
                if (vm.finish()) onFinished()
            } else {
                vm.next()
            }
        },
    )
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onBack: (() -> Unit)?,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
    onAgeSelect: (AgeRange) -> Unit,
    onSexSelect: (Sex) -> Unit,
    onLanguageSelect: (AppLanguage) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val animationsEnabled = rememberAnimationsEnabled()
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding()
            .imePadding(),
    ) {
        KTopBar(onBack = onBack, title = "Your profile")
        ProfileStepper(
            currentStep = state.step,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        )
        HorizontalDivider(color = KColors.OutlineVariant)
        AnimatedContent(
            targetState = state.step,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            transitionSpec = {
                if (!animationsEnabled) {
                    EnterTransition.None togetherWith ExitTransition.None
                } else {
                    val forward = targetState > initialState
                    (slideInHorizontally { w -> if (forward) w / 4 else -w / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { w -> if (forward) -w / 4 else w / 4 } + fadeOut())
                }
            },
            label = "profileStep",
        ) { step ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 24.dp, bottom = 16.dp),
            ) {
                when (step) {
                    1 -> NameStep(state, onFirstNameChange, onLastNameChange, onNicknameChange)
                    2 -> AgeStep(selected = state.ageRange, onSelect = onAgeSelect)
                    3 -> SexStep(selected = state.sex, onSelect = onSexSelect)
                    else -> LanguageStep(selected = state.language, onSelect = onLanguageSelect)
                }
            }
        }
        BottomActionBar {
            PrimaryButton(
                text = state.ctaLabel,
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canContinue,
                disabledReason = state.disabledReason,
            )
        }
    }
}

@Composable
private fun StepHeader(title: String, subtitle: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium.copy(letterSpacing = (-0.025).em),
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        if (subtitle != null) {
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
        }
    }
}

private val NameKeyboardNext = KeyboardOptions(
    capitalization = KeyboardCapitalization.Words,
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Text,
    imeAction = ImeAction.Next,
)
private val NameKeyboardDone = NameKeyboardNext.copy(imeAction = ImeAction.Done)

@Composable
private fun NameStep(
    state: ProfileUiState,
    onFirstNameChange: (String) -> Unit,
    onLastNameChange: (String) -> Unit,
    onNicknameChange: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        StepHeader(
            title = "What should we call you?",
            subtitle = "Your doctor sees your full name. We use your nickname in the app.",
        )
        KTextField(
            value = state.firstName,
            onValueChange = onFirstNameChange,
            label = "First name",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardNext,
        )
        KTextField(
            value = state.lastName,
            onValueChange = onLastNameChange,
            label = "Last name",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardNext,
        )
        KTextField(
            value = state.nickname,
            onValueChange = onNicknameChange,
            label = "Nickname (optional)",
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = NameKeyboardDone,
        )
    }
}

@Composable
private fun AgeStep(selected: AgeRange?, onSelect: (AgeRange) -> Unit) {
    val columns = if (LocalDensity.current.fontScale >= 1.5f) 1 else 2
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        StepHeader(
            title = "What's your age range?",
            subtitle = "Age is one of the biggest factors in heart health.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            AgeRange.entries.chunked(columns).forEach { rowItems ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    rowItems.forEach { age ->
                        SelectionTile(
                            label = age.label,
                            selected = age == selected,
                            onClick = { onSelect(age) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    repeat(columns - rowItems.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

@Composable
private fun SexStep(selected: Sex?, onSelect: (Sex) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        StepHeader(title = "What sex were you assigned at birth?", subtitle = null)
        InlineAlert(
            kind = AlertKind.Info,
            text = "Heart disease can show different signs in men and women. This helps us use the right medical guidelines.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sex.entries.forEach { sex ->
                RadioRow(label = sex.label, selected = sex == selected, onClick = { onSelect(sex) })
            }
        }
        Text(
            text = "You can add your gender identity later in Account.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.OnSurfaceVariant,
        )
    }
}

@Composable
private fun LanguageStep(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        StepHeader(
            title = "Which language do you prefer?",
            subtitle = "We'll use it in the app and offer interpreters for doctor visits.",
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLanguage.entries.forEach { language ->
                RadioRow(label = language.label, selected = language == selected, onClick = { onSelect(language) }, bordered = false)
            }
        }
    }
}

@Composable
private fun PreviewProfile(state: ProfileUiState) {
    KirvanaTheme {
        ProfileScreen(
            state = state,
            onBack = {}, onFirstNameChange = {}, onLastNameChange = {}, onNicknameChange = {},
            onAgeSelect = {}, onSexSelect = {}, onLanguageSelect = {}, onContinue = {},
        )
    }
}

@Preview(name = "S-10a Name", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileNamePreview() =
    PreviewProfile(ProfileUiState(step = 1, firstName = "Margaret", lastName = "Ellis", nickname = "Maggie"))

@Preview(name = "S-10a Name – disabled", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileNameDisabledPreview() = PreviewProfile(ProfileUiState(step = 1))

@Preview(name = "S-10b Age", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileAgePreview() = PreviewProfile(ProfileUiState(step = 2, ageRange = AgeRange.AGE_60_69))

@Preview(name = "S-10b Age – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ProfileAgeLargeTextPreview() = PreviewProfile(ProfileUiState(step = 2, ageRange = AgeRange.AGE_60_69))

@Preview(name = "S-10c Sex", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileSexPreview() = PreviewProfile(ProfileUiState(step = 3, sex = Sex.FEMALE))

@Preview(name = "S-10d Language", widthDp = 360, heightDp = 800)
@Composable
private fun ProfileLanguagePreview() = PreviewProfile(ProfileUiState(step = 4, language = AppLanguage.EN))
