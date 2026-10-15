package com.example.kirvana.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** 40dp visual / 48dp touch filter chip. Selected = primary fill + check. */
@Composable
fun KChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 40.dp)
            .clip(KShapes.Pill)
            .background(if (selected) KColors.Primary else KColors.Surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, KColors.FieldBorder, KShapes.Pill))
            .selectable(selected = selected, role = Role.Tab, onClick = onClick)
            .padding(start = if (selected) 10.dp else 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (selected) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) Color.White else KColors.Ink,
        )
    }
}

/** Horizontally scrolling single-select chip row; 24dp start padding so the last chip is cut off on purpose. */
@Composable
fun ChipRow(labels: List<String>, selected: String, onSelect: (String) -> Unit, modifier: Modifier = Modifier) {
    LazyRow(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        contentPadding = PaddingValues(start = 24.dp, end = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(labels, key = { it }) { label ->
            KChip(label = label, selected = label == selected, onClick = { onSelect(label) })
        }
    }
}

/** Age-range tile (radio). Parent must apply Modifier.selectableGroup(). */
@Composable
fun SelectionTile(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val shape = if (selected) KShapes.Card else KShapes.Input
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .clip(shape)
            .background(if (selected) KColors.PrimaryContainer else KColors.Surface)
            .border(if (selected) 2.dp else 1.dp, if (selected) KColors.Primary else KColors.FieldBorder, shape)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
    ) {
        if (selected) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(22.dp))
        }
        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            ),
            color = if (selected) KColors.Primary else KColors.Ink,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Radio list row (sex, language). [bordered] = S-10c card style; false = S-10d list style
 * (caller draws dividers). Text after " · " renders in onSurfaceVariant when not selected.
 */
@Composable
fun RadioRow(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    bordered: Boolean = true,
) {
    val shape = if (selected || !bordered) KShapes.Card else KShapes.Input
    val borderModifier = when {
        !bordered -> Modifier
        selected -> Modifier.border(2.dp, KColors.Primary, shape)
        else -> Modifier.border(1.dp, KColors.FieldBorder, shape)
    }
    val background = when {
        selected -> KColors.PrimaryContainer
        bordered -> KColors.Surface
        else -> Color.Transparent
    }
    val text = buildAnnotatedString {
        val split = label.indexOf(" · ")
        if (split < 0 || selected) {
            append(label)
        } else {
            append(label.substring(0, split))
            withStyle(SpanStyle(color = KColors.OnSurfaceVariant)) { append(label.substring(split)) }
        }
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(background)
            .then(borderModifier)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (selected) Icons.Rounded.RadioButtonChecked else Icons.Rounded.RadioButtonUnchecked,
            contentDescription = null,
            tint = if (selected) KColors.Primary else KColors.OnSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
            ),
            color = if (selected) KColors.Primary else KColors.Ink,
            modifier = Modifier.weight(1f),
        )
    }
}
