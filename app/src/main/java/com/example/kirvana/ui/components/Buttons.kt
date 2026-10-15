package com.example.kirvana.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.R
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** "Pill + arrow" primary CTA. One per screen. Disabled state always shows [disabledReason] below. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    disabledReason: String? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val focused by interaction.collectIsFocusedAsState()
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .pillFocusRing(enabled && (pressed || focused))
                .clip(KShapes.Pill)
                .background(if (enabled) KColors.Ink else KColors.DisabledContainer)
                .clickable(
                    interactionSource = interaction,
                    indication = ripple(color = Color.White),
                    enabled = enabled,
                    role = Role.Button,
                    onClick = onClick,
                )
                .padding(start = 24.dp, end = if (enabled) 6.dp else 24.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (enabled) {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f).padding(end = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                )
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (pressed) KColors.PrimaryPressed else KColors.Primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = ImageVector.vectorResource(R.drawable.ic_arrow_outward),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                }
            } else {
                Text(
                    text = text,
                    modifier = Modifier.weight(1f).padding(vertical = 12.dp),
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp),
                    color = KColors.OnDisabled,
                    textAlign = TextAlign.Center,
                )
            }
        }
        if (!enabled && disabledReason != null) {
            InfoLine(text = disabledReason)
        }
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(KShapes.Pill)
            .background(KColors.Surface)
            .border(1.dp, KColors.FieldBorder, KShapes.Pill)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
        }
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
            color = KColors.Ink,
            textAlign = TextAlign.Center,
        )
        if (leadingIcon != null) Spacer(Modifier.width(24.dp)) // keeps the label optically centred
    }
}

/** Text button: 16sp/500 primary, underlined, >= 48dp tall. */
@Composable
fun LinkButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                textDecoration = TextDecoration.Underline,
            ),
            color = KColors.Primary,
        )
    }
}

/** Pinned bottom area for the screen's CTA(s). Put it in Scaffold.bottomBar or at the bottom of a Column. */
@Composable
fun BottomActionBar(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(KColors.ScreenBackground)
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

/** `info` 20dp + 14sp #444B59, gap 8. Used under disabled CTAs. Read as one TalkBack node. */
@Composable
fun InfoLine(text: String, modifier: Modifier = Modifier, icon: ImageVector = Icons.Rounded.Info) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(icon, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(20.dp))
        Text(text = text, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
    }
}

/** Google brand button. Official G asset `R.drawable.ic_google_g` rendered untinted. */
@Composable
fun GoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Continue with Google",
    compact: Boolean = false,
) {
    SocialButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        compact = compact,
        container = KColors.Surface,
        content = KColors.Ink,
        borderColor = KColors.FieldBorder,
        logo = { size ->
            Image(painterResource(R.drawable.ic_google_g), contentDescription = null, modifier = Modifier.size(size))
        },
        logoSize = if (compact) 20.dp else 24.dp,
    )
}

/** Apple brand button: black fill, white official logo `R.drawable.ic_apple_logo` + white text. */
@Composable
fun AppleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Continue with Apple",
    compact: Boolean = false,
) {
    SocialButton(
        label = label,
        onClick = onClick,
        modifier = modifier,
        compact = compact,
        container = Color.Black,
        content = Color.White,
        borderColor = null,
        logo = { size ->
            Image(
                painterResource(R.drawable.ic_apple_logo),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
                modifier = Modifier.size(size),
            )
        },
        logoSize = if (compact) 18.dp else 22.dp,
    )
}

@Composable
private fun SocialButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier,
    compact: Boolean,
    container: Color,
    content: Color,
    borderColor: Color?,
    logo: @Composable (Dp) -> Unit,
    logoSize: Dp,
) {
    val base = modifier
        .fillMaxWidth()
        .heightIn(min = 56.dp)
        .clip(KShapes.Pill)
        .background(container)
        .then(if (borderColor != null) Modifier.border(1.dp, borderColor, KShapes.Pill) else Modifier)
        .clickable(role = Role.Button, indication = ripple(color = content),
            interactionSource = remember { MutableInteractionSource() }, onClick = onClick)
    if (compact) {
        Row(
            modifier = base.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        ) {
            logo(logoSize)
            Text(label, style = MaterialTheme.typography.labelMedium, color = content)
        }
    } else {
        Row(
            modifier = base.padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            logo(logoSize)
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = content,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.width(logoSize))
        }
    }
}
