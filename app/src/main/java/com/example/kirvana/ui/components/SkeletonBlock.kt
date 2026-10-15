package com.example.kirvana.ui.components
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** Loading placeholder: slow opacity pulse (0.4 ↔ 1, 1200ms), no shimmer. Static when animations are off. */
@Composable
fun SkeletonBlock(modifier: Modifier = Modifier, shape: Shape = KShapes.Input) {
    SkeletonBlockImpl(modifier = modifier, shape = shape, animate = rememberAnimationsEnabled())
}

@Composable
internal fun SkeletonBlockImpl(modifier: Modifier, shape: Shape, animate: Boolean) {
    val alpha: State<Float>? = if (animate) {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 1f,
            targetValue = 0.4f,
            animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "skeletonAlpha",
        )
    } else null
    Box(
        modifier = modifier
            .graphicsLayer { this.alpha = alpha?.value ?: 1f }
            .clip(shape)
            .background(KColors.DisabledContainer),
    )
}
