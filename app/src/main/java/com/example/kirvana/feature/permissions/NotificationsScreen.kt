package com.example.kirvana.feature.permissions

import android.Manifest
import android.annotation.SuppressLint
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.ui.components.BenefitRow
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShadow
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import com.example.kirvana.ui.theme.kShadow

@SuppressLint("InlinedApi") // POST_NOTIFICATIONS is only launched when SDK_INT >= 33.
@Composable
internal fun NotificationsRoute(vm: PermissionsViewModel, onDone: () -> Unit) {
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.onNotificationPermissionResult(granted)
        onDone()
    }
    NotificationsScreen(
        onAllow = {
            if (PermissionsViewModel.needsNotificationPermission(Build.VERSION.SDK_INT)) {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                vm.onNotificationPermissionResult(granted = true) // notifications are on by default below API 33
                onDone()
            }
        },
        onMaybeLater = {
            vm.onNotificationsSkipped()
            onDone()
        },
    )
}

@Composable
fun NotificationsScreen(
    onAllow: () -> Unit,
    onMaybeLater: () -> Unit,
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
                .padding(horizontal = 24.dp)
                .padding(top = 24.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            SampleNotificationCard()
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ScreenTitle(text = "Never miss what matters")
                Text(
                    text = "Turn on notifications for gentle, useful reminders. No ads.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                BenefitRow(
                    icon = Icons.Rounded.EventAvailable,
                    title = "Visit reminders",
                    subtitle = "A day before and an hour before",
                )
                BenefitRow(
                    icon = ImageVector.vectorResource(R.drawable.ic_lab_research),
                    title = "Results ready",
                    subtitle = "Know when your risk report is in",
                )
                BenefitRow(
                    icon = Icons.Rounded.Lightbulb,
                    title = "One daily heart tip",
                    subtitle = "At a time you choose",
                )
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Allow notifications", onClick = onAllow, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Maybe later", onClick = onMaybeLater, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

private const val SAMPLE_TITLE = "Your video visit starts in 1 hour"
private const val SAMPLE_BODY = "Dr. Priya Raman, Cardiology · 3:00 PM. Tap to check your camera."

@Composable
private fun SampleNotificationCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.PrimaryContainer)
            .padding(horizontal = 16.dp, vertical = 20.dp)
            .clearAndSetSemantics {
                contentDescription = "Example notification. KIRVANA · now. $SAMPLE_TITLE. $SAMPLE_BODY"
            },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .kShadow(KShadow.Small, KShapes.Input)
                .clip(KShapes.Input)
                .background(KColors.Surface)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            NotificationAppRow()
            Text(
                text = SAMPLE_TITLE,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = KColors.Ink,
            )
            Text(text = SAMPLE_BODY, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

/** Small wordmark row as shown in a system notification header: 20dp logo tile + "KIRVANA · now". */
@Composable
private fun NotificationAppRow() {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(KColors.Primary),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
                contentDescription = null,
                tint = KColors.Surface,
                modifier = Modifier.size(14.dp),
            )
        }
        Text(text = "KIRVANA · now", style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

@Preview(name = "S-13 Notifications", widthDp = 360, heightDp = 800)
@Composable
private fun NotificationsScreenPreview() {
    KirvanaTheme { NotificationsScreen(onAllow = {}, onMaybeLater = {}) }
}

@Preview(name = "S-13 Notifications – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun NotificationsScreenLargePreview() {
    KirvanaTheme { NotificationsScreen(onAllow = {}, onMaybeLater = {}) }
}
