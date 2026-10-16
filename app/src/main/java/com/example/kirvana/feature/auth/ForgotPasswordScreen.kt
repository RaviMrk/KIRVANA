package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun ForgotPasswordScreen(
    state: PasswordResetUiState,
    onBack: () -> Unit,
    onEmailChange: (String) -> Unit,
    onEmailBlur: () -> Unit,
    onSend: () -> Unit,
    onBackToLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack, title = "Reset password")
        AuthProgress(visible = state.sending)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle("Forgot your password?")
                Text(
                    text = "No problem. Enter the email you signed up with and we'll send you a link to make a new one.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            KTextField(
                value = state.email,
                onValueChange = onEmailChange,
                label = "Email",
                status = state.emailStatus,
                errorMessage = state.emailErrorMessage,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                onFocusLost = onEmailBlur,
            )
        }
        BottomActionBar {
            PrimaryButton(text = "Send reset link", onClick = onSend, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Back to log in", onClick = onBackToLogIn, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Preview(name = "S-09a Forgot password", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ForgotPasswordPreview() {
    KirvanaTheme {
        ForgotPasswordScreen(PasswordResetUiState(email = "margaret.ellis@gmail.com"), {}, {}, {}, {}, {})
    }
}
