package com.example.kirvana.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KShapes

/** 18dp primary icon + 14/500 primary text ("Article · Heart Health"). */
@Composable
fun TypeRow(icon: ImageVector, text: String, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(18.dp))
        Text(text = text, style = MaterialTheme.typography.labelMedium, color = KColors.Primary)
    }
}

@Composable
fun FeaturedArticleCard(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .border(1.dp, KColors.OutlineVariant, KShapes.Card)
            .clickable(role = Role.Button, onClick = onClick),
    ) {
        Box(Modifier.fillMaxWidth().height(140.dp)) {
            ImagePlaceholder(
                caption = "photo: ${item.imageCaption}",
                modifier = Modifier.fillMaxWidth().height(140.dp),
                shape = RectangleShape,
            )
            if (item.featured) {
                Text(
                    text = "Featured",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(KShapes.Pill)
                        .background(KColors.Accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            TypeRow(item.type.icon(), "${item.type.label()} · ${item.category.label}")
            Text(item.title, style = MaterialTheme.typography.titleMedium, color = KColors.Ink)
            Text(item.meta, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
fun CompactMediaRow(item: ContentItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 88.dp)
            .clip(KShapes.Input)
            .clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.size(88.dp), contentAlignment = Alignment.Center) {
            ImagePlaceholder(caption = "", modifier = Modifier.size(88.dp), shape = KShapes.Input)
            if (item.type == ContentType.VIDEO) {
                Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(32.dp))
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            TypeRow(item.type.icon(), item.type.label())
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, lineHeight = 22.sp),
                color = KColors.Ink,
            )
            Text(item.meta, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
fun ListCard(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(KShapes.Card)
            .background(KColors.Surface)
            .border(1.dp, KColors.OutlineVariant, KShapes.Card)
            .then(
                if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick)
                else Modifier.semantics(mergeDescendants = true) {},
            )
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        IconDisc(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = KColors.Ink)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
            }
        }
        if (onClick != null) {
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = KColors.OnSurfaceVariant, modifier = Modifier.size(24.dp))
        }
    }
}

/** Notification benefits: icon on a fixed 40dp column so text aligns. */
@Composable
fun BenefitRow(icon: ImageVector, title: String, subtitle: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        IconDisc(icon)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = KColors.Ink)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = KColors.OnSurfaceVariant)
        }
    }
}

@Composable
private fun IconDisc(icon: ImageVector) {
    Box(
        modifier = Modifier.size(40.dp).clip(CircleShape).background(KColors.PrimaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = null, tint = KColors.Primary, modifier = Modifier.size(24.dp))
    }
}
