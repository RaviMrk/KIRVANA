package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.KTopBar
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

private data class ConsentDetailCopy(val summary: List<String>, val legal: List<String>)

private fun ConsentItem.detailCopy(): ConsentDetailCopy = when (this) {
    ConsentItem.HIPAA -> ConsentDetailCopy(
        summary = listOf(
            "KIRVANA and your care team can see the health information you share in the app.",
            "We use it only to check your heart risk, arrange your care and keep your records.",
            "We never sell your information or use it for ads.",
            "You can take back this permission at any time in Account. It doesn't affect care you've already had.",
        ),
        legal = listOf(
            "1. Information covered. This authorization covers the health information you give KIRVANA, including your answers, measurements, visit notes and test results, and information your doctors share with KIRVANA to care for you.",
            "2. Who may use and share it. KIRVANA, its affiliated cardiologists and clinical staff, and the laboratories and pharmacies involved in your care may use and share this information only for treatment, payment and health care operations.",
            "3. Purpose. The information is used to assess your heart risk, provide and coordinate care, and keep accurate medical records.",
            "4. Your rights. You may refuse to sign this authorization; your treatment does not depend on it. You may revoke it in writing or in Account at any time, except where KIRVANA has already acted on it. Information shared under this authorization may be re-disclosed by the recipient and may no longer be protected by federal privacy rules.",
            "5. Expiration. This authorization stays in effect until you revoke it or close your KIRVANA account.",
        ),
    )
    ConsentItem.TIPS -> ConsentDetailCopy(
        summary = listOf(
            "We look at your answers, like your age range and check results.",
            "We use them to choose tips and articles that fit you.",
            "Your care from your doctors doesn't depend on this setting.",
            "You can turn it off at any time in Account.",
        ),
        legal = listOf(
            "1. Scope. With your permission, KIRVANA processes your profile answers, heart risk check results and in-app activity to personalise educational content.",
            "2. Limits. Personalisation is performed within KIRVANA. Your information is not sold, is not used for third-party advertising and is not shared with content partners.",
            "3. Withdrawal. You may withdraw this permission at any time in Account. After withdrawal, content will no longer be personalised, and the information used only for personalisation will be deleted within 30 days.",
        ),
    )
    ConsentItem.RESEARCH -> ConsentDetailCopy(
        summary = listOf(
            "We remove your name and other details that could identify you.",
            "Heart researchers study the data to learn how to prevent heart disease.",
            "Researchers can't use it to contact you.",
            "You can stop sharing at any time in Account.",
        ),
        legal = listOf(
            "1. De-identification. Before any data is shared for research, KIRVANA removes direct identifiers in line with the HIPAA de-identification standard (45 CFR 164.514).",
            "2. Recipients. De-identified data may be shared with academic institutions and non-profit research organisations studying cardiovascular health under written data use agreements that forbid re-identification.",
            "3. Withdrawal. You may stop sharing at any time in Account. Data that has already been shared in de-identified form cannot be recalled.",
            "4. No payment. You will not be paid for the use of de-identified data, and taking part does not affect your care.",
        ),
    )
}

@Composable
fun ConsentDetailScreen(item: ConsentItem, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val copy = item.detailCopy()
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        KTopBar(onBack = onBack, title = item.title)
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(top = 8.dp, bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "In plain language",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.semantics { heading() },
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(KShapes.Card)
                    .background(KColors.Surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                copy.summary.forEach { line ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier
                                .padding(top = 9.dp)
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(KColors.Primary),
                        )
                        Text(text = line, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
                    }
                }
            }
            Text(
                text = "Full legal text",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier
                    .padding(top = 16.dp)
                    .semantics { heading() },
            )
            copy.legal.forEach { paragraph ->
                Text(text = paragraph, style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
            }
        }
    }
}

@Preview(name = "Consent detail – HIPAA", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDetailHipaaPreview() {
    KirvanaTheme { ConsentDetailScreen(item = ConsentItem.HIPAA, onBack = {}) }
}

@Preview(name = "Consent detail – Research", widthDp = 360, heightDp = 800)
@Composable
private fun ConsentDetailResearchPreview() {
    KirvanaTheme { ConsentDetailScreen(item = ConsentItem.RESEARCH, onBack = {}) }
}
