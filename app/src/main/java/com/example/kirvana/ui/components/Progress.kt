package com.example.kirvana.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.kirvana.ui.theme.KColors

private val ProfileStepLabels = listOf("Name", "Age", "Sex", "Language")

/** Font scale at which the stepper drops its per-step labels for a single full-width text line. */
private const val STEPPER_COMPACT_FONT_SCALE = 1.5f

/**
 * 4-step profile stepper. [currentStep] is 1..4. Read by TalkBack as "Step 2 of 4: Age".
 * At large font scales the four labels no longer fit their columns, so only the circles stay in a
 * row and one wrapping line ("Step 2 of 4 · Age") carries the label at the full user font scale.
 */
@Composable
fun ProfileStepper(currentStep: Int, modifier: Modifier = Modifier) {
    val step = currentStep.coerceIn(1, ProfileStepLabels.size)
    val compact = LocalDensity.current.fontScale >= STEPPER_COMPACT_FONT_SCALE
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "Step $step of ${ProfileStepLabels.size}: ${ProfileStepLabels[step - 1]}"
            },
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
            ProfileStepLabels.forEachIndexed { index, label ->
                val number = index + 1
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StepCircle(number = number, done = number < step, current = number == step)
                    if (!compact) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = when {
                                    number == step -> FontWeight.Bold
                                    number < step -> FontWeight.Medium
                                    else -> FontWeight.Normal
                                },
                            ),
                            color = when {
                                number == step -> KColors.Primary
                                number < step -> KColors.Ink
                                else -> KColors.OnSurfaceVariant
                            },
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }
        if (compact) {
            Text(
                text = "Step $step of ${ProfileStepLabels.size} \u00B7 ${ProfileStepLabels[step - 1]}",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = KColors.Primary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun StepCircle(number: Int, done: Boolean, current: Boolean) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(
                when {
                    done -> KColors.Success
                    current -> KColors.Primary
                    else -> Color.Transparent
                },
            )
            .then(if (!done && !current) Modifier.border(1.5.dp, KColors.Outline, CircleShape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        if (done) {
            Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        } else {
            Text(
                text = number.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = if (current) Color.White else KColors.OnSurfaceVariant,
            )
        }
    }
}

/** Tour bars: 6dp tall, radius 3, gap 8. [current] is 0-based. Read as "Step 1 of 3". */
@Composable
fun TourProgressBars(current: Int, count: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics { contentDescription = "Step ${current + 1} of $count" },
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        repeat(count) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (index == current) KColors.Primary else KColors.OutlineVariant),
            )
        }
    }
}
