package com.example.kirvana.feature.entry

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.components.EcgLine
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.delay

/** S-01 shows for at most this long while the (mock) session loads. */
const val SPLASH_DURATION_MS: Long = 1_500L

/**
 * S-01 Splash. Stateless: it only reports when its time is up; [entryGraph] does the navigation.
 * It has no tap targets by design.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit, modifier: Modifier = Modifier) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MS)
        currentOnFinished()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(KColors.ScreenBackground)
            .systemBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterVertically),
        ) {
            SplashLogo()
            Text(
                text = "KIRVANA",
                style = KTextExtras.Wordmark.copy(fontSize = 32.sp, lineHeight = 40.sp),
                color = KColors.Primary,
            )
            Text(
                text = "Know your heart before it speaks.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            EcgLine(Modifier.padding(top = 8.dp))
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = KColors.Primary,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = "Private, secure, HIPAA compliant",
                style = MaterialTheme.typography.bodySmall,
                color = KColors.OnSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 88dp primary tile with a white `ecg_heart` (decorative; the "KIRVANA" text names the brand). */
@Composable
private fun SplashLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(88.dp)
            .background(KColors.Primary, RoundedCornerShape(24.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
            contentDescription = null,
            tint = KColors.Surface,
            modifier = Modifier.size(52.dp),
        )
    }
}

@Preview(name = "S-01 Splash", widthDp = 360, heightDp = 800, showBackground = true)
@Composable
private fun SplashScreenPreview() {
    KirvanaTheme { SplashScreen(onFinished = {}) }
}

@Preview(name = "S-01 Splash · 200%", widthDp = 360, heightDp = 800, fontScale = 2f, showBackground = true)
@Composable
private fun SplashScreenLargeFontPreview() {
    KirvanaTheme { SplashScreen(onFinished = {}) }
}
