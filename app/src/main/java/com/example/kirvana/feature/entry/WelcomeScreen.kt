package com.example.kirvana.feature.entry

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.components.BenefitRow
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.Wordmark
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow
import kotlinx.coroutines.launch

internal const val WELCOME_FEATURE_CHECK_TAG = "welcome_feature_check"
internal const val WELCOME_FEATURE_DOCTOR_TAG = "welcome_feature_doctor"
internal const val PRIVACY_SHEET_TITLE = "How we keep your data safe"

/** Feature cards fall back to one column at this font scale and above (200% text). */
private const val STACK_FONT_SCALE = 1.5f

/**
 * S-02 Welcome. Stateless with respect to navigation; only the privacy-sheet visibility is local UI state.
 */
@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit,
    onLogIn: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showPrivacy by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Wordmark(Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Know your heart with ease",
                style = KTextExtras.WelcomeHero,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Image(
                painter = painterResource(R.drawable.doctor),
                contentDescription = "Smiling cardiologist",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .clip(KShapes.FeatureCard),
            )
            FeatureCards()
        }

        BottomActionBar {
            PrimaryButton(
                text = "Get started",
                onClick = onGetStarted,
                modifier = Modifier.fillMaxWidth(),
            )
            LogInPrompt(
                onLogIn = onLogIn,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            PrivacyPill(
                onClick = { showPrivacy = true },
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (showPrivacy) {
        PrivacySheet(onDismiss = { showPrivacy = false })
    }
}

@Composable
private fun FeatureCards(modifier: Modifier = Modifier) {
    val stacked = LocalDensity.current.fontScale >= STACK_FONT_SCALE
    val ecgHeart = ImageVector.vectorResource(R.drawable.ic_ecg_heart)
    val stethoscope = ImageVector.vectorResource(R.drawable.ic_stethoscope)

    if (stacked) {
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            FeatureCard(
                icon = ecgHeart, title = "Check your risk", subtitle = "10 minutes", highlighted = false,
                modifier = Modifier.fillMaxWidth().testTag(WELCOME_FEATURE_CHECK_TAG),
            )
            FeatureCard(
                icon = stethoscope, title = "See a doctor", subtitle = "By video", highlighted = true,
                modifier = Modifier.fillMaxWidth().testTag(WELCOME_FEATURE_DOCTOR_TAG),
            )
        }
    } else {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                icon = ecgHeart, title = "Check your risk", subtitle = "10 minutes", highlighted = false,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag(WELCOME_FEATURE_CHECK_TAG),
            )
            FeatureCard(
                icon = stethoscope, title = "See a doctor", subtitle = "By video", highlighted = true,
                modifier = Modifier.weight(1f).fillMaxHeight().testTag(WELCOME_FEATURE_DOCTOR_TAG),
            )
        }
    }
}

/**
 * White card (ink icon circle) or blue Primary card (white icon circle). Informational only, not clickable.
 * White on Primary #2D6BEA is about 4.9:1, which passes for the 14sp subtitle.
 */
@Composable
private fun FeatureCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    highlighted: Boolean,
    modifier: Modifier = Modifier,
) {
    val container = if (highlighted) KColors.Primary else KColors.Surface
    val titleColor = if (highlighted) KColors.Surface else KColors.Ink
    val subtitleColor = if (highlighted) KColors.Surface else KColors.OnSurfaceVariant
    val circleColor = if (highlighted) KColors.Surface else KColors.Ink
    val iconTint = if (highlighted) KColors.Primary else KColors.Surface

    Column(
        modifier = modifier
            .kShadow(if (highlighted) KShadow.BlueFeature else KShadow.Feature, KShapes.FeatureCard)
            .background(container, KShapes.FeatureCard)
            .semantics(mergeDescendants = true) {}
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(circleColor, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(26.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                lineHeight = 24.sp,
                letterSpacing = (-0.02).em,
            ),
            color = titleColor,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = subtitleColor,
        )
    }
}

/** "Have an account? Log in": one 48dp-min button so TalkBack reads it as a single action. */
@Composable
private fun LogInPrompt(onLogIn: () -> Unit, modifier: Modifier = Modifier) {
    val text = buildAnnotatedString {
        append("Have an account? ")
        withStyle(SpanStyle(color = KColors.Primary, fontWeight = FontWeight.SemiBold)) {
            append("Log in")
        }
    }
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(KShapes.Pill)
            .clickable(role = Role.Button, onClickLabel = "Log in", onClick = onLogIn)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = KColors.OnSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** White pill "HIPAA compliant · Data encrypted". M3 clickable Surface already enforces a 48dp touch target. */
@Composable
private fun PrivacyPill(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        shape = KShapes.Pill,
        color = KColors.Surface,
        contentColor = KColors.Primary,
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, modifier = Modifier.size(20.dp))
            Text(
                text = "HIPAA compliant · Data encrypted",
                style = MaterialTheme.typography.labelMedium,
                color = KColors.Primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PrivacySheet(onDismiss: () -> Unit) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
    ) {
        PrivacySheetContent(
            onClose = {
                scope.launch { sheetState.hide() }.invokeOnCompletion {
                    if (!sheetState.isVisible) onDismiss()
                }
            },
        )
    }
}

@Composable
private fun PrivacySheetContent(onClose: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = PRIVACY_SHEET_TITLE,
            style = MaterialTheme.typography.titleLarge,
            color = KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        BenefitRow(
            icon = Icons.Rounded.Lock,
            title = "Your data is encrypted",
            subtitle = "Your health information is locked when it's stored and when it's sent.",
        )
        BenefitRow(
            icon = Icons.Rounded.VerifiedUser,
            title = "HIPAA compliant",
            subtitle = "We follow U.S. health privacy law to keep your records private.",
        )
        BenefitRow(
            icon = Icons.Rounded.Block,
            title = "We never sell your health information.",
            subtitle = "We never share it or use it for ads. You choose what to share.",
        )
        SecondaryButton(
            text = "Got it",
            onClick = onClose,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@Preview(name = "S-02 Welcome", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun WelcomeScreenPreview() {
    KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
}

@Preview(name = "S-02 Welcome · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun WelcomeScreenLargeFontPreview() {
    KirvanaTheme { WelcomeScreen(onGetStarted = {}, onLogIn = {}) }
}

@Preview(name = "S-02 Privacy sheet content", widthDp = 360, showBackground = true)
@Composable
private fun PrivacySheetContentPreview() {
    KirvanaTheme { PrivacySheetContent(onClose = {}) }
}
