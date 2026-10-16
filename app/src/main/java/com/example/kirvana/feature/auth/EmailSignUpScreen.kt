package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.EmailValidator
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.PasswordRulesChecklist
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun EmailSignUpScreen(
    state: AuthUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onPasswordChange: (String) -> Unit,
    onCreateAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack, title = "Sign up with email")
        AuthProgress(visible = state.signUpLoading)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                placeholder = "name@example.com",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                onFocusLost = onEmailBlur,
            )
            KTextField(
                value = state.password,
                onValueChange = onPasswordChange,
                label = "Password",
                placeholder = "Create a password",
                isPassword = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            )
            PasswordRulesChecklist(met = state.passwordRules)
        }
        BottomActionBar {
            PrimaryButton(
                text = "Create account",
                onClick = onCreateAccount,
                modifier = Modifier.fillMaxWidth(),
                enabled = state.canCreateAccount,
                disabledReason = state.createAccountDisabledReason,
            )
        }
    }
}

@Preview(name = "S-06a Empty", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailEmptyPreview() {
    KirvanaTheme { EmailSignUpScreen(AuthUiState(), {}, {}, {}, {}, {}) }
}

@Preview(name = "S-06b Error", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailErrorPreview() {
    val email = "margaret.ellis@gmail"
    KirvanaTheme {
        EmailSignUpScreen(
            AuthUiState(
                email = email,
                password = "Sunris2",
                emailTouched = true,
                emailError = EmailValidator.validate(email),
                passwordRules = setOf(PasswordRule.CAPITAL, PasswordRule.NUMBER),
            ),
            {}, {}, {}, {}, {},
        )
    }
}

@Preview(name = "S-06c Valid", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun EmailValidPreview() {
    KirvanaTheme {
        EmailSignUpScreen(
            AuthUiState(
                email = "margaret.ellis@gmail.com",
                password = "Sunrise#2026",
                emailTouched = true,
                passwordRules = PasswordRules.evaluate("Sunrise#2026"),
            ),
            {}, {}, {}, {}, {},
        )
    }
}
