package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.AppleButton
import com.example.kirvana.ui.components.GoogleButton
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun LoginScreen(
    state: AuthUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onForgotPassword: () -> Unit,
    onLogIn: () -> Unit,
    onGoogle: () -> Unit,
    onApple: () -> Unit,
    onPhone: () -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = state.loginLoading || state.socialLoading != null)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            ScreenTitle("Welcome back", Modifier.padding(bottom = 4.dp))
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onFocusLost = onEmailBlur,
            )
            // "Forgot password?" sits directly under the field it relates to.
            Column(Modifier.fillMaxWidth()) {
                KTextField(
                    value = state.password,
                    onValueChange = onPasswordChange,
                    label = "Password",
                    isPassword = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                )
                LinkButton(
                    text = "Forgot password?",
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.End),
                )
            }
            state.loginError?.let { InlineAlert(kind = AlertKind.Error, text = it, liveRegion = true) }
            PrimaryButton(text = "Log in", onClick = onLogIn, modifier = Modifier.fillMaxWidth())
            OrDivider(text = "or log in with", modifier = Modifier.padding(top = 4.dp))
            SocialGrid(onGoogle = onGoogle, onApple = onApple, onPhone = onPhone)
        }
        FooterPrompt(
            prompt = "New to KIRVANA?",
            action = "Create account",
            onAction = onCreateAccount,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Composable
private fun OrDivider(text: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        HorizontalDivider(Modifier.weight(1f), color = KColors.OutlineVariant)
        Text(text, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        HorizontalDivider(Modifier.weight(1f), color = KColors.OutlineVariant)
    }
}

/** 3-across grid with an 8dp gap. At font scale ≥ 1.5 it falls back to 1 column. */
@Composable
private fun SocialGrid(onGoogle: () -> Unit, onApple: () -> Unit, onPhone: () -> Unit) {
    val stacked = LocalDensity.current.fontScale >= 1.5f
    // Short visible labels need full TalkBack labels.
    fun Modifier.a11y(label: String, action: () -> Unit) = clearAndSetSemantics {
        contentDescription = label
        role = Role.Button
        onClick { action(); true }
    }
    if (stacked) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            GoogleButton(onGoogle, Modifier.fillMaxWidth().a11y("Log in with Google", onGoogle), label = "Google", compact = true)
            AppleButton(onApple, Modifier.fillMaxWidth().a11y("Log in with Apple", onApple), label = "Apple", compact = true)
            CompactPhoneButton(onPhone, Modifier.fillMaxWidth().a11y("Log in with phone", onPhone))
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoogleButton(onGoogle, Modifier.weight(1f).a11y("Log in with Google", onGoogle), label = "Google", compact = true)
            AppleButton(onApple, Modifier.weight(1f).a11y("Log in with Apple", onApple), label = "Apple", compact = true)
            CompactPhoneButton(onPhone, Modifier.weight(1f).a11y("Log in with phone", onPhone))
        }
    }
}

/** Compact secondary pill for the S-05 grid: 56dp, 1dp field border, 20dp primary `smartphone` icon + 14sp/500 "Phone". */
@Composable
private fun CompactPhoneButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .heightIn(min = Dimens.SecondaryButtonHeight)
            .clip(KShapes.Pill)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(20.dp))
        Text("Phone", style = MaterialTheme.typography.labelMedium, color = KColors.Ink)
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun LoginPreview() {
    KirvanaTheme {
        LoginScreen(
            state = AuthUiState(email = "margaret.ellis@gmail.com", password = "Sunrise#"),
            onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {}, onForgotPassword = {},
            onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun LoginLargeTextPreview() {
    KirvanaTheme {
        LoginScreen(
            state = AuthUiState(loginError = AuthViewModel.LOGIN_FAILED),
            onBack = {}, onEmailChange = {}, onEmailBlur = {}, onPasswordChange = {}, onForgotPassword = {},
            onLogIn = {}, onGoogle = {}, onApple = {}, onPhone = {}, onCreateAccount = {},
        )
    }
}
