package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras

enum class OtpVisualState { Default, Error, Expired, Success }

/**
 * Pure input rule for the OTP field:
 * - keeps digits only, max [length];
 * - a multi-character insert after existing digits (paste / SMS autofill) replaces the code with the pasted digits;
 * - typing past [length] is ignored.
 */
internal fun sanitizeOtpInput(previous: String, raw: String, length: Int): String {
    val digits = raw.filter { it.isDigit() }
    return when {
        digits.length <= length -> digits
        digits.length - previous.length > 1 && digits.startsWith(previous) ->
            digits.drop(previous.length).take(length)
        else -> digits.take(length)
    }
}

/**
 * ONE text field visually split into [length] boxes so TalkBack reads it as a single input.
 * Caret always sits at the end: typing advances, backspace moves back.
 */
@Composable
fun OtpField(
    value: String,
    onValueChange: (String) -> Unit,
    visualState: OtpVisualState,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester = remember { FocusRequester() },
    length: Int = 6,
) {
    var focused by remember { mutableStateOf(false) }
    val enabled = visualState != OtpVisualState.Expired
    val description = "Verification code, ${value.length} of $length digits entered"

    BasicTextField(
        value = TextFieldValue(text = value, selection = TextRange(value.length)),
        onValueChange = { tfv ->
            val next = sanitizeOtpInput(previous = value, raw = tfv.text, length = length)
            if (next != value) onValueChange(next)
        },
        enabled = enabled,
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        cursorBrush = SolidColor(KColors.Primary),
        modifier = modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .onFocusChanged { focused = it.isFocused }
            .semantics {
                contentDescription = description
                contentType = ContentType.SmsOtpCode
            },
        decorationBox = { innerTextField ->
            Box {
                // The real (invisible) text input; must be composed exactly once.
                Box(Modifier.size(1.dp).alpha(0f)) { innerTextField() }
                Row(
                    modifier = Modifier.fillMaxWidth().clearAndSetSemantics {},
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val currentIndex = value.length
                    repeat(length) { index ->
                        OtpBox(
                            digit = value.getOrNull(index),
                            isCurrent = focused && visualState == OtpVisualState.Default && index == currentIndex,
                            state = visualState,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun OtpBox(digit: Char?, isCurrent: Boolean, state: OtpVisualState, modifier: Modifier) {
    val shape = RoundedCornerShape(if (state == OtpVisualState.Default) 16.dp else 20.dp)
    val fill = when (state) {
        OtpVisualState.Default -> KColors.Surface
        OtpVisualState.Error -> KColors.ErrorContainer
        OtpVisualState.Expired -> KColors.DisabledContainer
        OtpVisualState.Success -> KColors.SuccessContainer
    }
    val borderModifier = when (state) {
        OtpVisualState.Default ->
            if (isCurrent) Modifier.border(2.dp, KColors.Primary, shape)
            else Modifier.border(1.dp, KColors.FieldBorder, shape)
        OtpVisualState.Error -> Modifier.border(2.dp, KColors.Error, shape)
        OtpVisualState.Expired -> Modifier.dashedBorder(1.dp, KColors.FieldBorder, 20.dp)
        OtpVisualState.Success -> Modifier.border(2.dp, KColors.Success, shape)
    }
    Box(
        modifier = modifier
            .heightIn(min = 60.dp)
            .clip(shape)
            .background(fill)
            .then(borderModifier),
        contentAlignment = Alignment.Center,
    ) {
        when {
            digit != null && state != OtpVisualState.Expired ->
                Text(text = digit.toString(), style = KTextExtras.OtpDigit, color = KColors.Ink)
            isCurrent ->
                Box(Modifier.width(2.dp).height(28.dp).background(KColors.Primary))
        }
    }
}
