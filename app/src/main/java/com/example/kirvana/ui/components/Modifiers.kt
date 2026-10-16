package com.example.kirvana.ui.components

import androidx.compose.ui.Modifier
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
