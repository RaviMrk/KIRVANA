package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.R
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun ConsentRoute(
    vm: ConsentViewModel,
    onBack: () -> Unit,
    onLearnMore: (ConsentItem) -> Unit,
    onContinue: () -> Unit,
) {
    val state by vm.state.collectAsStateWithLifecycle()
    ConsentScreen(
        state = state,
        onBack = onBack,
        onHipaaChange = vm::setHipaaAgreed,
        onTipsChange = vm::setPersonalisedTips,
        onResearchChange = vm::setResearch,
        onLearnMore = onLearnMore,
        onContinue = { if (vm.submit()) onContinue() },
    )
}

@Composable
fun ConsentScreen(
    state: ConsentUiState,
    onBack: () -> Unit,
    onHipaaChange: (Boolean) -> Unit,
    onTipsChange: (Boolean) -> Unit,
    onResearchChange: (Boolean) -> Unit,
    onLearnMore: (ConsentItem) -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        KTopBar(onBack = onBack, title = "Your privacy")
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "You decide how your data is used. Change this anytime.",
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
            )
            HipaaCard(
                agreed = state.hipaaAgreed,
                onAgreedChange = onHipaaChange,
                onLearnMore = { onLearnMore(ConsentItem.HIPAA) },
            )
            OptionalConsentCard(
                item = ConsentItem.TIPS,
                description = "Use your answers to suggest tips and articles that fit you.",
                checked = state.personalisedTips,
                onCheckedChange = onTipsChange,
                onLearnMore = { onLearnMore(ConsentItem.TIPS) },
            )
            OptionalConsentCard(
                item = ConsentItem.RESEARCH,
                description = "Share data with your name removed to help heart research.",
                checked = state.research,
                onCheckedChange = onResearchChange,
                onLearnMore = { onLearnMore(ConsentItem.RESEARCH) },
            )
        }
        HorizontalDivider(color = KColors.OutlineVariant)
        BottomActionBar {
            PrimaryButton(
                text = "Continue",
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canContinue,
                disabledReason = state.disabledReason,
            )
        }
    }
}

private val CardTitleStyle @Composable get() = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HipaaCard(agreed: Boolean, onAgreedChange: (Boolean) -> Unit, onLearnMore: () -> Unit) {
    val shape = if (agreed) KShapes.Card else KShapes.Input
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(KColors.Surface)
            .border(
                width = if (agreed) 2.dp else 1.dp,
                color = if (agreed) KColors.Primary else KColors.FieldBorder,
                shape = shape,
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // FlowRow: at large font scales the badge wraps below the title instead of breaking it mid-word.
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = ConsentItem.HIPAA.title,
                style = CardTitleStyle,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            if (agreed) {
                StatusBadge(Icons.Rounded.Check, "Agreed", KColors.SuccessContainer, KColors.Success)
            } else {
                StatusBadge(
                    ImageVector.vectorResource(R.drawable.ic_emergency),
                    "Required",
                    KColors.AccentContainer,
                    KColors.Accent,
                )
            }
        }
        Text(
            text = "Lets KIRVANA and your doctors use your health information to check your heart risk and care for you.",
            style = MaterialTheme.typography.bodySmall,
            color = KColors.OnSurfaceVariant,
        )
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .toggleable(value = agreed, role = Role.Checkbox, onValueChange = onAgreedChange),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = agreed,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = KColors.Primary,
                        uncheckedColor = KColors.Outline,
                        checkmarkColor = KColors.Surface,
                    ),
                )
                Text(text = "I agree", style = CardTitleStyle, color = KColors.Ink)
            }
            LearnMoreLink(itemTitle = ConsentItem.HIPAA.title, onClick = onLearnMore)
        }
    }
}

@Composable
private fun OptionalConsentCard(
    item: ConsentItem,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onLearnMore: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = CardTitleStyle,
                    color = KColors.Ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = if (checked) "Optional · On" else "Optional · Off",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent = if (checked) {
                    { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(SwitchDefaults.IconSize)) }
                } else {
                    null
                },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = KColors.Primary,
                    checkedThumbColor = KColors.Surface,
                    checkedIconColor = KColors.Primary,
                    uncheckedTrackColor = KColors.DisabledContainer,
                    uncheckedBorderColor = KColors.Outline,
                    uncheckedThumbColor = KColors.Outline,
                ),
            )
        }
        Text(text = description, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        LearnMoreLink(itemTitle = item.title, onClick = onLearnMore)
    }
}

@Composable
private fun StatusBadge(icon: ImageVector, text: String, container: Color, content: Color) {
    Row(
        modifier = Modifier
            .clip(KShapes.Pill)
            .background(container)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(16.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = content)
    }
}

@Composable
private fun LearnMoreLink(itemTitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = "Learn more about $itemTitle", onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "Learn more", style = MaterialTheme.typography.labelMedium, color = KColors.Primary)
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PreviewConsent(state: ConsentUiState) {
    KirvanaTheme {
        ConsentScreen(
            state = state, onBack = {}, onHipaaChange = {}, onTipsChange = {}, onResearchChange = {},
            onLearnMore = {}, onContinue = {},
        )
    }
}

@Preview(name = "S-12a Consent default", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDefaultPreview() = PreviewConsent(ConsentUiState())

@Preview(name = "S-12b Consent given", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentGivenPreview() = PreviewConsent(ConsentUiState(hipaaAgreed = true, personalisedTips = true))

@Preview(name = "S-12a – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun ConsentLargePreview() = PreviewConsent(ConsentUiState())
