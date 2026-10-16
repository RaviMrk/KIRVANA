package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun PhoneScreen(
    state: AuthUiState,
    pickerOpen: Boolean,
    countryQuery: String,
    onBack: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onOpenCountryPicker: () -> Unit,
    onCountryQueryChange: (String) -> Unit,
    onCountrySelected: (Country) -> Unit,
    onDismissCountryPicker: () -> Unit,
    onSendCode: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = state.smsLoading)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            ScreenTitle("What's your phone number?")
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mobile number",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (focused) KColors.Primary else KColors.Ink,
                    modifier = Modifier.clearAndSetSemantics { },
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CountrySelector(country = state.country, onClick = onOpenCountryPicker)
                    PhoneNumberField(
                        digits = state.phoneDigits,
                        onDigitsChange = onPhoneChange,
                        onDone = onSendCode,
                        focused = focused,
                        interactionSource = interaction,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            WhyWeAskCard()
        }
        BottomActionBar {
            PrimaryButton(
                text = "Send code",
                onClick = onSendCode,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canSendCode,
                disabledReason = state.sendCodeDisabledReason,
            )
        }
    }

    if (pickerOpen) {
        CountryPickerSheet(
            selected = state.country,
            query = countryQuery,
            onQueryChange = onCountryQueryChange,
            onSelect = onCountrySelected,
            onDismiss = onDismissCountryPicker,
        )
    }
}

/** Shows "US +1" as text (not a flag), so it reads clearly and TalkBack reads "Country: United States, plus 1". */
@Composable
private fun CountrySelector(country: Country, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .widthIn(min = 104.dp)
            .heightIn(min = Dimens.FieldHeight)
            .clip(KShapes.Input)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Input)
            .clickable(role = Role.Button, onClickLabel = "Choose country", onClick = onClick)
            .semantics { contentDescription = "Country: ${country.name}, plus ${country.dialCode.removePrefix("+")}" }
            .padding(start = 14.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = country.short,
            modifier = Modifier.clearAndSetSemantics { },
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
        )
        Icon(Icons.Rounded.ArrowDropDown, contentDescription = null, tint = KColors.OnSurfaceVariant)
    }
}

/** Value = digits only. The display is formatted by [UsPhoneVisualTransformation]. Opens the phone keypad. */
@Composable
private fun PhoneNumberField(
    digits: String,
    onDigitsChange: (String) -> Unit,
    onDone: () -> Unit,
    focused: Boolean,
    interactionSource: MutableInteractionSource,
    modifier: Modifier = Modifier,
) {
    BasicTextField(
        value = digits,
        onValueChange = onDigitsChange,
        modifier = modifier.semantics {
            contentDescription = "Mobile number"
            contentType = ContentType.PhoneNumberNational
        },
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = KColors.Ink, letterSpacing = 0.02.em),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        visualTransformation = UsPhoneVisualTransformation,
        interactionSource = interactionSource,
        cursorBrush = SolidColor(KColors.Primary),
        decorationBox = { inner ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(
                        width = if (focused) 2.dp else 1.dp,
                        color = if (focused) KColors.Primary else KColors.FieldBorder,
                        shape = KShapes.Input,
                    )
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart,
            ) { inner() }
        },
    )
}

@Composable
private fun WhyWeAskCard() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(KColors.Surface)
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(Icons.AutoMirrored.Rounded.HelpOutline, contentDescription = null, tint = KColors.Primary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                "Why we ask",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
            )
            Text(
                "We'll text you a code to confirm it's you, and send visit reminders. We never share your number or use it for ads.",
                style = MaterialTheme.typography.bodyMedium,
                color = KColors.OnSurfaceVariant,
            )
        }
    }
}

@Preview(name = "S-07a Phone", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PhonePreview() {
    KirvanaTheme {
        PhoneScreen(
            state = AuthUiState(phoneDigits = "5550123456", country = Countries.all.first()),
            pickerOpen = false, countryQuery = "",
            onBack = {}, onPhoneChange = {}, onOpenCountryPicker = {}, onCountryQueryChange = {},
            onCountrySelected = {}, onDismissCountryPicker = {}, onSendCode = {},
        )
    }
}

@Preview(name = "S-07a Phone partial", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun PhonePartialPreview() {
    KirvanaTheme {
        PhoneScreen(
            state = AuthUiState(phoneDigits = "555012"),
            pickerOpen = false, countryQuery = "",
            onBack = {}, onPhoneChange = {}, onOpenCountryPicker = {}, onCountryQueryChange = {},
            onCountrySelected = {}, onDismissCountryPicker = {}, onSendCode = {},
        )
    }
}
