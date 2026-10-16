package com.example.kirvana.feature.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TimerOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.data.auth.OtpChannel
import com.example.kirvana.ui.components.AlertKind
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InlineAlert
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.OtpField
import com.example.kirvana.ui.components.OtpVisualState
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
fun OtpScreen(
    state: OtpUiState,
    onBack: () -> Unit,
    onChangeDestination: () -> Unit,
    onCodeChange: (String) -> Unit,
    onVerify: () -> Unit,
    onTryAgain: () -> Unit,
    onResend: () -> Unit,
    onSendNewCode: () -> Unit,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val status = state.status
    val canType = status == OtpStatus.Default || status == OtpStatus.Entering || status is OtpStatus.Error
    // Focus box 1 on entry, after "Try again" and after a new code is sent.
    LaunchedEffect(state.focusRequests, canType) {
        if (canType) focusRequester.requestFocus()
    }

    Column(modifier.authScreen()) {
        KTopBar(onBack = onBack)
        AuthProgress(visible = status == OtpStatus.Verifying || state.sending)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Dimens.ScreenMargin)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle(OtpCopy.title(state.channel))
                Text(
                    text = buildAnnotatedString {
                        append(OtpCopy.sentPrefix(state.channel))
                        withStyle(SpanStyle(color = KColors.Ink, fontWeight = FontWeight.Medium)) { append(state.destination) }
                        append(".")
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
                if (status != OtpStatus.Success) {
                    LinkButton(text = OtpCopy.changeLabel(state.channel), onClick = onChangeDestination)
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OtpField(
                    value = state.code,
                    onValueChange = onCodeChange,
                    visualState = status.toVisualState(),
                    focusRequester = focusRequester,
                )
                StatusAlert(state)
            }
            if (state.timersVisible) Timers(state, onResend)
            if (state.channel == OtpChannel.EMAIL && status != OtpStatus.Success) {
                InlineAlert(kind = AlertKind.Info, text = OtpCopy.SPAM_HINT)
            }
        }
        BottomActionBar {
            val fill = Modifier.fillMaxWidth()
            when (status) {
                is OtpStatus.Error -> PrimaryButton(OtpCopy.TRY_AGAIN, onTryAgain, fill)
                OtpStatus.Expired, OtpStatus.Locked -> PrimaryButton(OtpCopy.SEND_NEW_CODE, onSendNewCode, fill)
                OtpStatus.Success -> PrimaryButton(OtpCopy.CONTINUE, onContinue, fill)
                else -> PrimaryButton(
                    text = OtpCopy.VERIFY,
                    onClick = onVerify,
                    modifier = fill,
                    // While Verifying the button stays enabled (the VM ignores taps), so it never shows a disabled pill without a reason.
                    enabled = state.canVerify || status == OtpStatus.Verifying,
                    disabledReason = OtpCopy.verifyHint(state.code.length),
                )
            }
        }
    }
}

private fun OtpStatus.toVisualState(): OtpVisualState = when (this) {
    is OtpStatus.Error -> OtpVisualState.Error
    OtpStatus.Expired, OtpStatus.Locked -> OtpVisualState.Expired
    OtpStatus.Success -> OtpVisualState.Success
    else -> OtpVisualState.Default
}

/** Results are shown as icon + text in a polite live region, never as colour alone. */
@Composable
private fun StatusAlert(state: OtpUiState) {
    when (val s = state.status) {
        is OtpStatus.Error -> InlineAlert(AlertKind.Error, OtpCopy.wrongCode(state.channel, s.triesLeft), icon = Icons.Rounded.Error, liveRegion = true)
        OtpStatus.Expired -> InlineAlert(AlertKind.Warning, OtpCopy.EXPIRED, icon = Icons.Rounded.TimerOff, liveRegion = true)
        OtpStatus.Locked -> InlineAlert(AlertKind.Warning, OtpCopy.LOCKED, icon = Icons.Rounded.Lock, liveRegion = true)
        OtpStatus.Success -> InlineAlert(AlertKind.Success, OtpCopy.success(state.channel), icon = Icons.Rounded.CheckCircle, liveRegion = true)
        else -> Unit
    }
}

@Composable
private fun Timers(state: OtpUiState, onResend: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // The visible text ticks every second. The semantics (live region) only change every 30s, so TalkBack isn't chatty.
        Row(
            modifier = Modifier.clearAndSetSemantics {
                contentDescription = state.announcement
                liveRegion = LiveRegionMode.Polite
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Schedule, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(20.dp))
            Text(OtpCopy.expiresIn(state.expiresInSec), style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
        }
        PromptRow(prompt = OtpCopy.DIDNT_GET_IT) {
            if (state.canResend) {
                LinkButton(text = OtpCopy.RESEND_CODE, onClick = onResend)
            } else {
                Text(
                    text = if (state.resendInSec == 0) OtpCopy.RESEND_CODE else OtpCopy.resendIn(state.resendInSec), // cooldown over but busy: plain, non-tappable
                    modifier = Modifier
                        .heightIn(min = Dimens.MinTouch)
                        .wrapContentHeight(Alignment.CenterVertically)
                        .padding(horizontal = 4.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnDisabled,
                )
            }
        }
    }
}

// ---- Previews ---------------------------------------------------------------

private fun preview(status: OtpStatus, code: String = "", channel: OtpChannel = OtpChannel.SMS, expires: Int = 598, resend: Int = 58) =
    OtpUiState(
        channel = channel,
        destination = if (channel == OtpChannel.SMS) "(555) 012-3456" else "margaret.ellis@gmail.com",
        code = code, status = status, expiresInSec = expires, resendInSec = resend,
        announcement = OtpCopy.announcement(expires),
    )

@Composable
private fun OtpPreviewHost(state: OtpUiState) {
    KirvanaTheme { OtpScreen(state, {}, {}, {}, {}, {}, {}, {}, {}) }
}

@Preview(name = "S-08a Default", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpDefaultPreview() = OtpPreviewHost(preview(OtpStatus.Default))

@Preview(name = "S-08b Entering", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpEnteringPreview() = OtpPreviewHost(preview(OtpStatus.Entering, "482", expires = 581, resend = 41))

@Preview(name = "S-08c Error", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpErrorPreview() = OtpPreviewHost(preview(OtpStatus.Error(2), "482190", expires = 492, resend = 0))

@Preview(name = "S-08d Expired", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpExpiredPreview() = OtpPreviewHost(preview(OtpStatus.Expired, expires = 0, resend = 0))

@Preview(name = "S-08e Success", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpSuccessPreview() = OtpPreviewHost(preview(OtpStatus.Success, "482735"))

@Preview(name = "S-08f Email", showBackground = true, widthDp = 360, heightDp = 800)
@Composable private fun OtpEmailPreview() = OtpPreviewHost(preview(OtpStatus.Entering, "7", OtpChannel.EMAIL, expires = 590, resend = 50))
