package com.example.kirvana.feature.auth

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.R
import com.example.kirvana.navigation.LocalSnackbarHostState
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.launch

@Composable
fun CheckEmailScreen(
    email: String,
    onClose: () -> Unit,
    onResend: () -> Unit,
    onOpenEmailApp: () -> Unit,
    onBackToLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.authScreen()) {
        KTopBar(onBack = onClose, navIcon = Icons.Rounded.Close, navContentDescription = "Close")
        BoxWithConstraints(Modifier.weight(1f)) {
            // Vertically centred when it fits, scrollable at 200% text.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxHeight)
                    .padding(horizontal = Dimens.ScreenMargin),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SpotIllustration(
                    symbol = ImageVector.vectorResource(R.drawable.ic_mark_email_unread),
                    badge = Icons.Rounded.Key,
                    size = 176.dp,
                    modifier = Modifier.padding(bottom = 16.dp),
                )
                Text(
                    text = "Check your email",
                    style = MaterialTheme.typography.headlineLarge,
                    color = KColors.Ink,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.semantics { heading() },
                )
                Text(
                    text = buildAnnotatedString {
                        append("We sent a reset link to ")
                        withStyle(SpanStyle(color = KColors.Ink, fontWeight = FontWeight.Medium)) { append(email) }
                        append(". The link works for 30 minutes.")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                PromptRow(prompt = "Didn't get it?", centered = true, modifier = Modifier.fillMaxWidth()) {
                    LinkButton(text = "Resend email", onClick = onResend)
                }
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Open email app", onClick = onOpenEmailApp, modifier = Modifier.fillMaxWidth())
            SecondaryButton(text = "Back to log in", onClick = onBackToLogIn, modifier = Modifier.fillMaxWidth())
        }
    }
}

/** Holds the side effects (snackbars, Intent) so that [CheckEmailScreen] stays stateless. The graph and tests call this. */
@Composable
internal fun CheckEmailRoute(vm: PasswordResetViewModel, onBackToLogIn: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()
    val snackbar = LocalSnackbarHostState.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    LaunchedEffect(vm) {
        vm.events.collect { event ->
            if (event is PasswordResetEvent.SentAgain) snackbar.showSnackbar("Email sent again")
        }
    }
    CheckEmailScreen(
        email = state.email,
        onClose = onBackToLogIn,
        onResend = vm::resend,
        onOpenEmailApp = {
            if (!context.openEmailApp()) scope.launch { snackbar.showSnackbar("No email app found") }
        },
        onBackToLogIn = onBackToLogIn,
    )
}

/** Opens the user's email inbox app. Returns false when no app handles CATEGORY_APP_EMAIL. */
internal fun Context.openEmailApp(): Boolean = try {
    startActivity(
        Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_APP_EMAIL)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
    )
    true
} catch (e: ActivityNotFoundException) {
    false
}

@Preview(name = "S-09b Check email", showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun CheckEmailPreview() {
    KirvanaTheme { CheckEmailScreen("margaret.ellis@gmail.com", {}, {}, {}, {}) }
}
