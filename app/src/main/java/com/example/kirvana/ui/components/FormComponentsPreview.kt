package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Preview(widthDp = 360, heightDp = 2200, showBackground = true)
@Composable
private fun FormComponentsPreview() {
    KirvanaTheme {
        Column(
            Modifier.background(KColors.ScreenBackground).verticalScroll(rememberScrollState()).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            KTopBar(onBack = {}, title = "Reset password")
            ScreenTitle("Create your account")
            PrimaryButton("Get started", onClick = {})
            PrimaryButton("Create account", onClick = {}, enabled = false,
                disabledReason = "Enter your email and a password that meets all 4 needs.")
            SecondaryButton("Continue with phone", onClick = {}, leadingIcon = Icons.Rounded.Smartphone)
            LinkButton("Forgot password?", onClick = {})
            GoogleButton(onClick = {})
            AppleButton(onClick = {})
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoogleButton(onClick = {}, label = "Google", compact = true, modifier = Modifier.weight(1f))
                AppleButton(onClick = {}, label = "Apple", compact = true, modifier = Modifier.weight(1f))
            }
            KTextField("", {}, label = "Email", placeholder = "name@example.com")
            KTextField("margaret.ellis@gmail", {}, label = "Email", status = FieldStatus.Error,
                errorMessage = "This email is missing its ending. Try margaret.ellis@gmail.com")
            KTextField("margaret.ellis@gmail.com", {}, label = "Email", status = FieldStatus.Valid)
            KTextField("margaret.ellis@gmail.com", {}, label = "Email", status = FieldStatus.Disabled)
            KTextField("Sunrise#2026", {}, label = "Password", isPassword = true)
            PasswordRulesChecklist(met = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER))
            PasswordRulesChecklist(met = PasswordRule.entries.toSet())
            OtpField("48", {}, OtpVisualState.Default)
            OtpField("482190", {}, OtpVisualState.Error)
            OtpField("", {}, OtpVisualState.Expired)
            OtpField("482735", {}, OtpVisualState.Success)
            InlineAlert(AlertKind.Error, "That code doesn't match. Check your texts and try again. You have 2 tries left.")
            InlineAlert(AlertKind.Warning, "This code has expired. For your safety, codes only work for 10 minutes.",
                icon = Icons.Rounded.TimerOff)
            InlineAlert(AlertKind.Success, "Phone number confirmed")
            InlineAlert(AlertKind.Info, "Not in your inbox? Check your Spam or Promotions folder.")
            KTopBar(onBack = {}, navIcon = Icons.Rounded.Close, navContentDescription = "Close")
            BottomActionBar { PrimaryButton("Continue", onClick = {}) }
        }
    }
}
