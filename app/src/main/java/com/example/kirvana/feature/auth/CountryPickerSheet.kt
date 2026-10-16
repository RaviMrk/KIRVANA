package com.example.kirvana.feature.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.data.model.Countries
import com.example.kirvana.data.model.Country
import com.example.kirvana.ui.components.KIconAction
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import com.example.kirvana.ui.theme.KirvanaTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CountryPickerSheet(
    selected: Country,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val hideThenDismiss: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { onDismiss() }
    }
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
        dragHandle = { BottomSheetDefaults.DragHandle(width = 32.dp, height = 4.dp, color = KColors.Outline) },
    ) {
        CountryPickerContent(
            selected = selected,
            query = query,
            onQueryChange = onQueryChange,
            onSelect = { country -> onSelect(country); hideThenDismiss() },
            onClose = hideThenDismiss,
        )
    }
}

@Composable
private fun CountryPickerContent(
    selected: Country,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (Country) -> Unit,
    onClose: () -> Unit,
) {
    val results = remember(query) { filterCountries(query) }
    Column(Modifier.navigationBarsPadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = Dimens.ScreenMargin, end = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Choose your country",
                style = MaterialTheme.typography.titleLarge,
                color = KColors.Ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            KIconAction(icon = Icons.Rounded.Close, contentDescription = "Close", onClick = onClose)
        }
        CountrySearchField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.padding(start = Dimens.ScreenMargin, end = Dimens.ScreenMargin, top = 8.dp, bottom = 12.dp),
        )
        LazyColumn(Modifier.fillMaxWidth().selectableGroup()) {
            itemsIndexed(results, key = { _, c -> c.iso }) { index, country ->
                CountryRow(
                    country = country,
                    selected = country.iso == selected.iso,
                    onClick = { onSelect(country) },
                )
                if (index < results.lastIndex) HorizontalDivider(color = KColors.OutlineVariant)
            }
        }
    }
}

@Composable
private fun CountrySearchField(value: String, onValueChange: (String) -> Unit, modifier: Modifier = Modifier) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyMedium.copy(color = KColors.Ink),
        cursorBrush = SolidColor(KColors.Primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = "Search country or code" },
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = Dimens.FieldHeight)
                    .background(KColors.Surface, KShapes.Input)
                    .border(1.dp, KColors.FieldBorder, KShapes.Input)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = KColors.OnSurfaceVariant)
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text("Search country or code", style = MaterialTheme.typography.bodyMedium, color = KColors.OnSurfaceVariant)
                    }
                    inner()
                }
            }
        },
    )
}

/** 56dp+ row. Selected = check icon + primary tint on primaryContainer + SemiBold, so it is never shown by colour alone. */
@Composable
private fun CountryRow(country: Country, selected: Boolean, onClick: () -> Unit) {
    val weight = if (selected) FontWeight.SemiBold else FontWeight.Normal
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .background(if (selected) KColors.PrimaryContainer else Color.Transparent)
            .padding(start = Dimens.ScreenMargin, end = if (selected) Dimens.ScreenMargin else 60.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = country.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight),
            color = if (selected) KColors.Primary else KColors.Ink,
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = country.dialCode,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = weight),
                color = if (selected) KColors.Primary else KColors.OnSurfaceVariant,
            )
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = KColors.Primary)
        }
    }
}

@Preview(name = "S-07b Country picker", showBackground = true, widthDp = 360, heightDp = 700)
@Composable
private fun CountryPickerPreview() {
    KirvanaTheme {
        Box(Modifier.background(KColors.Surface)) {
            CountryPickerContent(selected = Countries.all.first(), query = "", onQueryChange = {}, onSelect = {}, onClose = {})
        }
    }
}
