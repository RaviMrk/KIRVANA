package com.example.kirvana.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors

/**
 * README focus ring: `0 0 0 2 #fff, 0 0 0 4 #2D6BEA` around a pill.
 * Drawn OUTSIDE the bounds, so apply it BEFORE `clip()` in the modifier chain.
 */
internal fun Modifier.pillFocusRing(visible: Boolean): Modifier =
    if (!visible) this else this.drawBehind {
        val ring = 2.dp.toPx()
        val outer = ring * 2
        drawRoundRect(
            color = KColors.Primary,
            topLeft = Offset(-outer, -outer),
            size = Size(size.width + outer * 2, size.height + outer * 2),
            cornerRadius = CornerRadius(size.height / 2 + outer),
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(-ring, -ring),
            size = Size(size.width + ring * 2, size.height + ring * 2),
            cornerRadius = CornerRadius(size.height / 2 + ring),
        )
    }

/** Dashed rounded border (Expired OTP boxes, disabled text field). Apply AFTER `background()`. */
internal fun Modifier.dashedBorder(
    width: Dp,
    color: Color,
    cornerRadius: Dp,
    dash: Dp = 6.dp,
    gap: Dp = 4.dp,
): Modifier = this.drawBehind {
    val stroke = width.toPx()
    drawRoundRect(
        color = color,
        topLeft = Offset(stroke / 2, stroke / 2),
        size = Size(size.width - stroke, size.height - stroke),
        cornerRadius = CornerRadius(cornerRadius.toPx()),
        style = Stroke(
            width = stroke,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash.toPx(), gap.toPx()), 0f),
        ),
    )
}

/**
 * Caps the font scale for chrome labels that live in fixed-width slots (stepper, bottom nav) so a
 * short word never breaks mid-word at 200%. Body content keeps the full user scale.
 */
@Composable
internal fun CappedFontScale(max: Float = 1.3f, content: @Composable () -> Unit) {
    val d = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(d.density, d.fontScale.coerceAtMost(max)), content = content)
}
