package com.example.kirvana.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kirvana.domain.validation.PasswordRule
import com.example.kirvana.domain.validation.PasswordRules
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** Live password-rules list. Each rule is one TalkBack node: "One number, done" / "One number, not done". */
@Composable
fun PasswordRulesChecklist(met: Set<PasswordRule>, modifier: Modifier = Modifier) {
    val allMet = met.containsAll(PasswordRule.entries)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(if (allMet) KShapes.Card else RoundedCornerShape(24.dp))
            .background(if (allMet) KColors.SuccessContainer else KColors.Surface)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = PasswordRules.header(met),
            style = MaterialTheme.typography.labelMedium,
            color = if (allMet) KColors.Success else KColors.Ink,
            modifier = Modifier.semantics { heading() },
        )
        PasswordRule.entries.forEach { rule ->
            val done = rule in met
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 24.dp)
                    .clearAndSetSemantics {
                        contentDescription = "${rule.label}, ${if (done) "done" else "not done"}"
                        liveRegion = LiveRegionMode.Polite
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = null,
                    tint = if (done) KColors.Success else KColors.OnSurfaceVariant,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = rule.label,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (done) FontWeight.Medium else FontWeight.Normal,
                    ),
                    color = if (done) KColors.Success else KColors.OnSurfaceVariant,
                )
            }
        }
    }
}
