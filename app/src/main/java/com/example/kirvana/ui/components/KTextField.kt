package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

enum class FieldStatus { Default, Error, Valid, Disabled }

/**
 * Label-above text field (README "Text field").
 * - [onFocusLost] fires only when the field loses focus after having had it (validation on blur).
 * - Password fields get a 48dp show/hide toggle whose content description flips.
 */
@Composable
fun KTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    status: FieldStatus = FieldStatus.Default,
    errorMessage: String? = null,
    isPassword: Boolean = false,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onFocusLost: () -> Unit = {},
    leading: (@Composable () -> Unit)? = null,
    singleLine: Boolean = true,
) {
    var focused by remember { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val currentOnFocusLost by rememberUpdatedState(onFocusLost)

    val enabled = status != FieldStatus.Disabled
    val isError = status == FieldStatus.Error
    val labelColor = when {
        !enabled -> KColors.OnDisabled
        isError -> KColors.Error
        focused -> KColors.Primary
        else -> KColors.Ink
    }
    val (borderWidth, borderColor) = when {
        isError -> 2.dp to KColors.Error
        focused && enabled -> 2.dp to KColors.Primary
        else -> 1.dp to KColors.FieldBorder
    }
    val effectiveKeyboard =
        if (isPassword && keyboardOptions.keyboardType == KeyboardType.Unspecified) {
            keyboardOptions.copy(keyboardType = KeyboardType.Password)
        } else keyboardOptions
    val textStyle = MaterialTheme.typography.bodyMedium.copy(
        color = if (enabled) KColors.Ink else KColors.OnDisabled,
    )

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        // The label is announced through the field's contentDescription, so hide this copy from TalkBack.
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = labelColor,
            modifier = Modifier.clearAndSetSemantics {},
        )
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = textStyle,
            keyboardOptions = effectiveKeyboard,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation()
            else VisualTransformation.None,
            cursorBrush = SolidColor(KColors.Primary),
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { state ->
                    val wasFocused = focused
                    focused = state.isFocused
                    if (wasFocused && !state.isFocused) currentOnFocusLost()
                }
                .semantics {
                    contentDescription = label
                    if (isError && errorMessage != null) error(errorMessage)
                },
            decorationBox = { innerTextField ->
                val shape = KShapes.Input
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(shape)
                        .background(if (enabled) KColors.Surface else KColors.DisabledContainer)
                        .then(
                            if (enabled) Modifier.border(borderWidth, borderColor, shape)
                            else Modifier.dashedBorder(1.dp, KColors.FieldBorder, 16.dp),
                        )
                        .padding(start = 16.dp, end = if (isPassword) 4.dp else 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (leading != null) leading()
                    Box(Modifier.weight(1f).padding(vertical = 16.dp)) {
                        if (value.isEmpty() && placeholder != null) {
                            Text(
                                text = placeholder,
                                style = MaterialTheme.typography.bodyMedium,
                                color = KColors.OnSurfaceVariant,
                                modifier = Modifier.clearAndSetSemantics {},
                            )
                        }
                        innerTextField()
                    }
                    when {
                        isPassword -> PasswordToggle(
                            visible = passwordVisible,
                            onToggle = { passwordVisible = !passwordVisible },
                        )
                        isError -> Icon(Icons.Rounded.Error, contentDescription = null,
                            tint = KColors.Error, modifier = Modifier.size(24.dp))
                        status == FieldStatus.Valid -> Icon(Icons.Rounded.CheckCircle, contentDescription = null,
                            tint = KColors.Success, modifier = Modifier.size(24.dp))
                        !enabled -> Icon(Icons.Rounded.Lock, contentDescription = null,
                            tint = KColors.OnDisabled, modifier = Modifier.size(20.dp))
                    }
                }
            },
        )
        if (isError && errorMessage != null) {
            Row(
                modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {
                    liveRegion = LiveRegionMode.Polite
                },
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(Icons.Rounded.Error, contentDescription = null, tint = KColors.Error,
                    modifier = Modifier.padding(top = 1.dp).size(18.dp))
                Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = KColors.Error)
            }
        }
    }
}

@Composable
private fun PasswordToggle(visible: Boolean, onToggle: () -> Unit) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
            contentDescription = if (visible) "Hide password" else "Show password",
            tint = KColors.OnSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
    }
}
