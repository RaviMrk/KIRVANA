package com.example.kirvana.feature.learn

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.ui.components.PrimaryButton
import com.example.kirvana.ui.theme.Dimens
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes
import kotlinx.coroutines.launch

private val SheetScrim = Color(0x8C1A1F2B) // rgba(26,31,43,.55)

/** S-16c. Each tap calls [onSelect] right away, so the article behind updates live. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TextSizeSheet(
    selected: TextSize,
    onSelect: (TextSize) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    val close: () -> Unit = {
        scope.launch { sheetState.hide() }.invokeOnCompletion { if (!sheetState.isVisible) onDismiss() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = KShapes.Sheet,
        containerColor = KColors.Surface,
        scrimColor = SheetScrim,
        dragHandle = {
            Box(
                Modifier
                    .padding(top = 12.dp)
                    .size(width = 32.dp, height = 4.dp)
                    .background(KColors.Outline, RoundedCornerShape(2.dp)),
            )
        },
    ) {
        Column(
            modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 8.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Text size",
                    style = MaterialTheme.typography.titleLarge,
                    color = KColors.Ink,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                IconButton(onClick = close, modifier = Modifier.size(Dimens.MinTouch).offset(x = 12.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = KColors.Ink)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .clip(KShapes.Input)
                    .border(1.dp, KColors.Outline, KShapes.Input)
                    .selectableGroup(),
            ) {
                TextSize.entries.forEachIndexed { index, size ->
                    if (index > 0) VerticalDivider(thickness = 1.dp, color = KColors.Outline)
                    TextSizeOption(
                        size = size,
                        selected = size == selected,
                        onClick = { onSelect(size) },
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                    )
                }
            }

            Text(
                text = "Applies to all articles. Adds to your phone's own text size setting.",
                style = MaterialTheme.typography.bodySmall,
                color = KColors.OnSurfaceVariant,
            )

            PrimaryButton(text = "Done", onClick = close)
        }
    }
}

@Composable
private fun TextSizeOption(size: TextSize, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val content = if (selected) Color.White else KColors.Ink
    Column(
        modifier = modifier
            .heightIn(min = 64.dp)
            .background(if (selected) KColors.Primary else KColors.Surface)
            .selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Row(
            modifier = Modifier.clearAndSetSemantics { }, // "Aa" is a visual preview only
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = content, modifier = Modifier.size(18.dp))
            Text(
                text = "Aa",
                color = content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = size.bodySp.sp,
                    lineHeight = (size.bodySp + 6).sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
        }
        Text(
            text = size.label,
            color = if (selected) Color.White else KColors.OnSurfaceVariant,
            style = if (selected) MaterialTheme.typography.labelMedium else MaterialTheme.typography.bodySmall,
            textAlign = TextAlign.Center,
        )
    }
}
