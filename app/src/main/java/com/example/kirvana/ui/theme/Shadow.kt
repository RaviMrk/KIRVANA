package com.example.kirvana.ui.theme

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp

enum class KShadow { Feature, BlueFeature, BottomNav, Small }

/** CSS `box-shadow: 0 <offsetY> <blur> <color>` from the README. */
internal data class KShadowSpec(val offsetY: Dp, val blur: Dp, val color: Color)

private val ShadowNavy = Color(0xFF1E3C8C)      // rgb(30,60,140)
private val ShadowDeepNavy = Color(0xFF1B3A6B)  // rgb(27,58,107)

internal fun KShadow.spec(): KShadowSpec = when (this) {
    KShadow.Feature -> KShadowSpec(offsetY = 12.dp, blur = 32.dp, color = ShadowNavy.copy(alpha = 0.12f))
    KShadow.BlueFeature -> KShadowSpec(offsetY = 12.dp, blur = 32.dp, color = KColors.Primary.copy(alpha = 0.30f))
    KShadow.BottomNav -> KShadowSpec(offsetY = (-4).dp, blur = 20.dp, color = ShadowNavy.copy(alpha = 0.08f))
    KShadow.Small -> KShadowSpec(offsetY = 2.dp, blur = 8.dp, color = ShadowDeepNavy.copy(alpha = 0.12f))
}

/**
 * Soft drop shadow drawn behind the content in [shape]. Apply it BEFORE `background`/`clip`
 * in the modifier chain, e.g. `Modifier.kShadow(KShadow.Feature, KShapes.FeatureCard).background(KColors.Surface, KShapes.FeatureCard)`.
 */
fun Modifier.kShadow(kind: KShadow, shape: Shape): Modifier {
    val spec = kind.spec()
    return dropShadow(
        shape = shape,
        shadow = Shadow(
            radius = spec.blur,
            color = spec.color,
            offset = DpOffset(x = 0.dp, y = spec.offsetY),
        ),
    )
}
