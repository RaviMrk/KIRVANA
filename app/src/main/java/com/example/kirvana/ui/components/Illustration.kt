package com.example.kirvana.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/**
 * 200dp primaryContainer disc + 104dp primary symbol + 56dp ink badge (white icon) top-right.
 * All proportions scale with [size]. Decorative: hidden from TalkBack.
 */
@Composable
fun SpotIllustration(symbol: ImageVector, badge: ImageVector, modifier: Modifier = Modifier, size: Dp = 200.dp) {
    Box(modifier.size(size).clearAndSetSemantics {}) {
        Box(
            modifier = Modifier.size(size).clip(CircleShape).background(KColors.PrimaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(symbol, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(size * 0.52f))
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = -(size * 0.02f), y = size * 0.06f)
                .size(size * 0.28f)
                .clip(CircleShape)
                .background(KColors.Ink),
            contentAlignment = Alignment.Center,
        ) {
            Icon(badge, contentDescription = null, tint = Color.White, modifier = Modifier.size(size * 0.14f))
        }
    }
}

private val PlaceholderCaption = TextStyle(
    fontFamily = FontFamily.Monospace, // JetBrains-Mono-like
    fontSize = 12.sp,
    lineHeight = 16.sp,
    color = KColors.OnSurfaceVariant,
)

/**
 * Striped slot for real photography (README: not part of the UI). Size comes from [modifier].
 * Blank [caption] draws stripes only (thumbnails). Decorative.
 */
@Composable
fun ImagePlaceholder(caption: String, modifier: Modifier = Modifier, shape: Shape = KShapes.FeatureCard) {
    Box(
        modifier = modifier
            .clip(shape)
            .background(KColors.PrimaryContainer)
            .drawBehind {
                // 135° repeating stripes: 10dp primaryContainer / 10dp primaryContainerAlt (measured perpendicular).
                val stripe = 10.dp.toPx()
                val period = (stripe * 2) * 1.41421356f // perpendicular period projected onto x
                val h = size.height
                var x = -h
                while (x < size.width + h) {
                    drawLine(
                        color = KColors.PrimaryContainerAlt,
                        start = Offset(x, h),
                        end = Offset(x + h, 0f),
                        strokeWidth = stripe,
                    )
                    x += period
                }
            }
            .clearAndSetSemantics {},
        contentAlignment = Alignment.BottomStart,
    ) {
        if (caption.isNotBlank()) {
            Text(text = caption, style = PlaceholderCaption, modifier = Modifier.padding(12.dp))
        }
    }
}
