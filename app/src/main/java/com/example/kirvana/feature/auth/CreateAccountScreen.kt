package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Mail
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.auth.SocialProvider
import com.example.kirvana.ui.components.AppleButton
import com.example.kirvana.ui.components.GoogleButton
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun CreateAccountScreen(
    socialLoading: SocialProvider?,
    onBack: () -> Unit,
    onGoogle: () -> Unit,
    onApple: () -> Unit,
    onEmail: () -> Unit,
    onPhone: () -> Unit,
    onLogIn: () -> Unit,
    onTerms: () -> Unit,
    onPrivacy: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // While a social sign-in is in flight every other entry point is inert, so a second flow can't start.
    val idle = socialLoading == null
    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = socialLoading != null)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle("Create your account")
                Text(
                    text = "Choose how you'd like to sign up. You can add another way later.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                GoogleButton(onClick = { if (idle) onGoogle() }, modifier = Modifier.fillMaxWidth())
                AppleButton(onClick = { if (idle) onApple() }, modifier = Modifier.fillMaxWidth())
                SecondaryButton(
                    text = "Continue with email",
                    onClick = { if (idle) onEmail() },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Rounded.Mail,
                )
                SecondaryButton(
                    text = "Continue with phone",
                    onClick = { if (idle) onPhone() },
                    modifier = Modifier.fillMaxWidth(),
                    leadingIcon = Icons.Rounded.Smartphone,
                )
            }
            TermsText(onTerms = onTerms, onPrivacy = onPrivacy)
            Spacer(Modifier.height(8.dp))
        }
        FooterPrompt(prompt = "Already have an account?", action = "Log in", onAction = { if (idle) onLogIn() })
    }
}

@Composable
private fun TermsText(onTerms: () -> Unit, onPrivacy: () -> Unit) {
    val linkStyles = TextLinkStyles(
        style = SpanStyle(
            color = KColors.Primary,
            fontWeight = FontWeight.Medium,
            textDecoration = TextDecoration.Underline,
        ),
    )
    val text = buildAnnotatedString {
        append("By continuing, you agree to our ")
        withLink(LinkAnnotation.Clickable(tag = "terms", styles = linkStyles) { onTerms() }) {
            append("Terms of Service")
        }
        append(" and ")
        withLink(LinkAnnotation.Clickable(tag = "privacy", styles = linkStyles) { onPrivacy() }) {
            append("Privacy Policy")
        }
        append(". We never sell your health information.")
    }
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall.copy(lineHeight = 22.sp),
        color = KColors.OnSurfaceVariant,
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CreateAccountPreview() {
    KirvanaTheme {
        CreateAccountScreen(
            socialLoading = null,
            onBack = {}, onGoogle = {}, onApple = {}, onEmail = {}, onPhone = {},
            onLogIn = {}, onTerms = {}, onPrivacy = {},
        )
    }
}
