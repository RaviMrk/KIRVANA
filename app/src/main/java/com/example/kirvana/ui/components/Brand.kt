package com.example.kirvana.ui.components
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.core.rememberAnimationsEnabled
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KTextExtras

/** Logo tile (36dp, radius 10, primary, white ecg_heart 22) + "KIRVANA" wordmark. Read once as "KIRVANA". */
@Composable
fun Wordmark(modifier: Modifier = Modifier, showTile: Boolean = true) {
    Row(
        modifier = modifier.clearAndSetSemantics { contentDescription = "KIRVANA" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        if (showTile) {
            Box(
                modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(KColors.Primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = ImageVector.vectorResource(R.drawable.ic_ecg_heart),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(text = "KIRVANA", style = KTextExtras.Wordmark, color = KColors.Primary)
    }
}

/** CSS `ease-in-out` (cubic-bezier(.42,0,.58,1)), as used by the HTML `kv-ecg` keyframes. */
private val EcgEasing = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private const val ECG_DRAW_FRACTION = 0.55f

/** `M2 28 H84 L92 28 L100 14 L110 44 L120 6 L130 50 L138 28 H238` in a 240×56 viewBox, scaled to the canvas. */
private fun ecgPath(sx: Float, sy: Float): Path = Path().apply {
    moveTo(2f * sx, 28f * sy)
    lineTo(84f * sx, 28f * sy)
    lineTo(92f * sx, 28f * sy)
    lineTo(100f * sx, 14f * sy)
    lineTo(110f * sx, 44f * sy)
    lineTo(120f * sx, 6f * sy)
    lineTo(130f * sx, 50f * sy)
    lineTo(138f * sx, 28f * sy)
    lineTo(238f * sx, 28f * sy)
}

/** Splash ECG: 240×56dp, 3dp primary stroke, 2.6s trace loop; static full line when animations are off. */
@Composable
fun EcgLine(modifier: Modifier = Modifier) {
    EcgLineImpl(modifier = modifier, animate = rememberAnimationsEnabled())
}

@Composable
internal fun EcgLineImpl(modifier: Modifier, animate: Boolean) {
    val phase: State<Float>? = if (animate) {
        rememberInfiniteTransition(label = "ecg").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(durationMillis = 2600, easing = LinearEasing), RepeatMode.Restart),
            label = "ecgPhase",
        )
    } else null
    val measure = remember { PathMeasure() }
    val segment = remember { Path() }

    Canvas(modifier.size(width = 240.dp, height = 56.dp).clearAndSetSemantics {}) {
        val full = ecgPath(size.width / 240f, size.height / 56f)
        val stroke = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        val p = phase?.value
        if (p == null) {
            drawPath(full, color = KColors.Primary, style = stroke)
            return@Canvas
        }
        measure.setPath(full, false)
        val length = measure.length
        // 0 → 55 %: dash-offset 340 → 0 (line draws in). 55 → 100 %: 0 → -340 (line erases from the start).
        val start: Float
        val end: Float
        if (p <= ECG_DRAW_FRACTION) {
            start = 0f
            end = length * EcgEasing.transform(p / ECG_DRAW_FRACTION)
        } else {
            start = length * EcgEasing.transform((p - ECG_DRAW_FRACTION) / (1f - ECG_DRAW_FRACTION))
            end = length
        }
        if (end > start) {
            segment.reset()
            measure.getSegment(start, end, segment, true)
            drawPath(segment, color = KColors.Primary, style = stroke)
        }
    }
}
