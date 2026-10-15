package com.example.kirvana.ui.components
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.kirvana.R
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.ContentType
import com.example.kirvana.navigation.MainTab
import com.example.kirvana.ui.theme.KColors
import com.example.kirvana.ui.theme.KirvanaTheme

private val PreviewFeatured = ContentItem(
    id = "bp-explained", type = ContentType.ARTICLE, category = Category.HEART_HEALTH,
    title = "Your blood pressure numbers, explained", meta = "6 min read · American Heart Association",
    imageCaption = "nurse checking blood pressure", featured = true,
)
private val PreviewVideo = ContentItem(
    id = "gentle-exercises", type = ContentType.VIDEO, category = Category.EXERCISE,
    title = "5 gentle exercises for a stronger heart", meta = "4 min watch · KIRVANA Care Team",
    imageCaption = "seated arm raises",
)

@Preview(widthDp = 360, heightDp = 2400, showBackground = true)
@Composable
private fun SelectionComponentsPreview() {
    KirvanaTheme {
        Column(
            Modifier.background(KColors.ScreenBackground).verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Wordmark(Modifier.padding(horizontal = 24.dp))
            EcgLine(Modifier.padding(horizontal = 24.dp))
            ChipRow(listOf("All", "Heart Health", "Nutrition", "Exercise", "Lifestyle", "Mental Wellbeing"), "All", {})
            Column(Modifier.padding(horizontal = 24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                ProfileStepper(currentStep = 2)
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SelectionTile("50–59", false, {}, Modifier.weight(1f))
                    SelectionTile("60–69", true, {}, Modifier.weight(1f))
                }
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    RadioRow("Female", true, {})
                    RadioRow("Male", false, {})
                    RadioRow("English", true, {}, bordered = false)
                    RadioRow("Español · Spanish", false, {}, bordered = false)
                }
                TourProgressBars(current = 0, count = 3)
                SpotIllustration(ImageVector.vectorResource(R.drawable.ic_monitor_heart), Icons.Rounded.Favorite)
                ImagePlaceholder("photo: smiling cardiologist", Modifier.fillMaxWidth().height(140.dp))
                FeaturedArticleCard(PreviewFeatured, {})
                CompactMediaRow(PreviewVideo, {})
                ListCard(Icons.Rounded.EventAvailable, "Appointment reminders", subtitle = "A day and an hour before", onClick = {})
                BenefitRow(Icons.Rounded.Lightbulb, "One daily heart tip", "At a time you choose")
                SkeletonBlock(Modifier.fillMaxWidth().height(236.dp), shape = com.example.kirvana.ui.theme.KShapes.Card)
                SkeletonBlock(Modifier.size(88.dp))
            }
            KBottomNav(current = MainTab.LEARN, onSelect = {})
        }
    }
}
