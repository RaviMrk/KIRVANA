package com.example.kirvana.feature.permissions

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.components.BottomActionBar
import com.example.kirvana.ui.components.InfoLine
import com.example.kirvana.ui.components.KTextField
import com.example.kirvana.ui.components.LinkButton
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.components.ScreenTitle
import com.example.kirvana.ui.components.SecondaryButton
import com.example.kirvana.ui.components.SpotIllustration
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme

@Composable
internal fun LocationRoute(vm: PermissionsViewModel, onDone: () -> Unit) {
    var showZipDialog by rememberSaveable { mutableStateOf(false) }
    var zip by rememberSaveable { mutableStateOf("") }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.onLocationPermissionResult(granted)
        onDone()
    }
    LocationScreen(
        onAllowLocation = { launcher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
        onEnterZip = { showZipDialog = true },
        onNotNow = {
            vm.onLocationSkipped()
            onDone()
        },
    )
    if (showZipDialog) {
        ZipCodeDialog(
            zip = zip,
            onZipChange = { zip = it },
            onSave = {
                if (vm.onZipEntered(zip)) {
                    showZipDialog = false
                    onDone()
                }
            },
            onDismiss = { showZipDialog = false },
        )
    }
}

@Composable
fun LocationScreen(
    onAllowLocation: () -> Unit,
    onEnterZip: () -> Unit,
    onNotNow: () -> Unit,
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
                symbol = Icons.Rounded.LocationOn,
                badge = Icons.Rounded.LocalHospital,
                size = 176.dp,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
            Spacer(Modifier.size(0.dp)) // + 16dp gap = the 16dp margin under the illustration in the design
            ScreenTitle(text = "Find heart care near you")
            Text(
                text = "Your location helps us show cardiologists licensed in your state and labs close to home.",
                style = MaterialTheme.typography.bodyLarge,
                color = KColors.OnSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = KColors.Primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "We only check your location while you use the app. We never share it.",
                    style = MaterialTheme.typography.bodySmall,
                    color = KColors.OnSurfaceVariant,
                )
            }
        }
        BottomActionBar {
            PrimaryButton(text = "Allow location", onClick = onAllowLocation, modifier = Modifier.fillMaxWidth())
            SecondaryButton(text = "Enter ZIP code instead", onClick = onEnterZip, modifier = Modifier.fillMaxWidth())
            LinkButton(text = "Not now", onClick = onNotNow, modifier = Modifier.align(Alignment.CenterHorizontally))
        }
    }
}

@Composable
fun ZipCodeDialog(
    zip: String,
    onZipChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
) {
    val valid = PermissionsViewModel.isValidZip(zip)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = KColors.Surface,
        shape = KShapes.FeatureCard,
        title = {
            Text("Enter your ZIP code", style = MaterialTheme.typography.titleLarge, color = KColors.Ink)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "We'll use it to show cardiologists and labs near you.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = KColors.OnSurfaceVariant,
                )
                KTextField(
                    value = zip,
                    onValueChange = { onZipChange(PermissionsViewModel.sanitizeZip(it)) },
                    label = "ZIP code",
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "5 digits",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                )
                if (!valid) InfoLine(text = "Enter all 5 digits to save.")
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = valid, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge)
            }
        },
    )
}

@Preview(name = "S-11 Location", widthDp = 360, heightDp = 800)
@Composable
private fun LocationScreenPreview() {
    KirvanaTheme { LocationScreen(onAllowLocation = {}, onEnterZip = {}, onNotNow = {}) }
}

@Preview(name = "S-11 Location – 200%", widthDp = 360, heightDp = 800, fontScale = 2f)
@Composable
private fun LocationScreenLargePreview() {
    KirvanaTheme { LocationScreen(onAllowLocation = {}, onEnterZip = {}, onNotNow = {}) }
}

@Preview(name = "ZIP dialog")
@Composable
private fun ZipCodeDialogPreview() {
    KirvanaTheme { ZipCodeDialog(zip = "941", onZipChange = {}, onSave = {}, onDismiss = {}) }
}
