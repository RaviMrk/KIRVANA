package com.example.kirvana.feature.permissions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun AllSetRoute(vm: AllSetViewModel, onStartCheck: () -> Unit, onGoHome: () -> Unit) {
    val title by vm.title.collectAsStateWithLifecycle()
    AllSetScreen(title = title, onStartCheck = onStartCheck, onGoHome = onGoHome)
}

@Composable
fun AllSetScreen(
    title: String,
    onStartCheck: () -> Unit,
    onGoHome: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .statusBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        ) {
            SpotIllustration(
                symbol = Icons.Rounded.TaskAlt,
                badge = Icons.Rounded.Favorite,
                size = 176.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.size(0.dp)) // + 16dp gap = 16dp margin under the illustration
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = KColors.Ink,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .semantics { heading() },
            )
            Text(
                text = "Next, take your heart risk check. It's the first step to knowing your heart.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
            Column(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .fillMaxWidth()
                    .clip(KShapes.Card)
                    .background(KColors.Surface)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FactRow(Icons.Rounded.Timer, "Takes about 10 minutes")
                FactRow(Icons.Rounded.PauseCircle, "Pause and finish later")
                FactRow(Icons.Rounded.Verified, "Reviewed by cardiologists")
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Start heart risk check", onClick = onStartCheck, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Go to Home", onClick = onGoHome, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
private fun FactRow(icon: ImageVector, text: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = KColors.Ink)
    }
}

@Preview(name = "S-14 All set", widthDp = 360, heightDp = 800)
@Composable
private fun AllSetPreview() {
    KirvanaTheme { AllSetScreen(title = "You're all set, Maggie", onStartCheck = {}, onGoHome = {}) }
}

@Preview(name = "S-14 All set – no name, 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun AllSetFallbackLargePreview() {
    KirvanaTheme { AllSetScreen(title = "You're all set", onStartCheck = {}, onGoHome = {}) }
}
