package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors

/** Root modifier for every auth screen: screen background, status bar inset, and moves up with the keyboard. */
internal fun Modifier.authScreen(): Modifier =
    this.fillMaxSize().background(KColors.ScreenBackground).statusBarsPadding().imePadding()

/** A 4dp indeterminate bar under the top bar while a mock request runs. It reserves its space so the layout doesn't jump. */
@Composable
internal fun AuthProgress(visible: Boolean) {
    if (visible) {
        LinearProgressIndicator(
            modifier = Modifier.fillMaxWidth(),
            color = KColors.Primary,
            trackColor = KColors.PrimaryContainer,
        )
    } else {
        Spacer(Modifier.height(4.dp))
    }
}

/** "Didn't get it? Resend code"–style row. Wraps at 200% text, and the prompt is centred in a 48dp line box. */
@Composable
internal fun PromptRow(
    prompt: String,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    FlowRow(
        modifier = modifier,
        horizontalArrangement = if (centered) {
            Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
        } else {
            Arrangement.spacedBy(4.dp)
        },
    ) {
        Text(
            text = prompt,
            modifier = Modifier
                .heightIn(min = Dimens.MinTouch)
                .wrapContentHeight(Alignment.CenterVertically),
            style = MaterialTheme.typography.bodyMedium,
            color = KColors.OnSurfaceVariant,
        )
        trailing()
    }
}

/** Bottom footer such as "Already have an account? Log in". */
@Composable
internal fun FooterPrompt(prompt: String, action: String, onAction: () -> Unit, modifier: Modifier = Modifier) {
    PromptRow(
        prompt = prompt,
        centered = true,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.ScreenMargin, vertical = 16.dp)
            .navigationBarsPadding(),
    ) {
        LinkButton(text = action, onClick = onAction)
    }
}
