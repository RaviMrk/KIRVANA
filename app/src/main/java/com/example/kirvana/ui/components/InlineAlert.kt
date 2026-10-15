package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

enum class AlertKind { Info, Success, Warning, Error }

private data class AlertColors(val container: Color, val content: Color, val icon: ImageVector)

private fun AlertKind.colors(): AlertColors = when (this) {
    AlertKind.Info -> AlertColors(KColors.PrimaryContainer, KColors.Primary, Icons.Rounded.Info)
    AlertKind.Success -> AlertColors(KColors.SuccessContainer, KColors.Success, Icons.Rounded.CheckCircle)
    AlertKind.Warning -> AlertColors(KColors.WarningContainer, KColors.Warning, Icons.Rounded.Schedule)
    AlertKind.Error -> AlertColors(KColors.ErrorContainer, KColors.Error, Icons.Rounded.Error)
}

/** Status is never colour alone: always icon + text. Set [liveRegion] for results that must be announced. */
@Composable
fun InlineAlert(
    kind: AlertKind,
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    liveRegion: Boolean = false,
) {
    val c = kind.colors()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(c.container)
            .semantics(mergeDescendants = true) {
                if (liveRegion) this.liveRegion = LiveRegionMode.Polite
            }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(icon ?: c.icon, contentDescription = null, tint = c.content, modifier = Modifier.size(24.dp))
        Text(text = text, style = MaterialTheme.typography.bodyMedium, color = c.content, modifier = Modifier.weight(1f))
    }
}
