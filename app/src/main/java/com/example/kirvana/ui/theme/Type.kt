package com.example.kirvana.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.example.kirvana.R

val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold),
)

private fun s(size: Int, line: Int, weight: FontWeight, letterSpacingEm: Double = 0.0) =
    TextStyle(
        fontFamily = Inter,
        fontSize = size.sp,
        lineHeight = line.sp,
        fontWeight = weight,
        letterSpacing = letterSpacingEm.em,
    )

val KTypography = Typography(
    displayLarge = s(34, 42, FontWeight.Medium, -0.03),
    displayMedium = s(32, 40, FontWeight.Medium, -0.03),   // Display
    displaySmall = s(28, 36, FontWeight.Medium, -0.025),
    headlineLarge = s(28, 36, FontWeight.Medium, -0.025),  // Screen titles
    headlineMedium = s(24, 32, FontWeight.Medium),         // Headline
    headlineSmall = s(22, 30, FontWeight.Medium),
    titleLarge = s(20, 28, FontWeight.Medium),             // Title
    titleMedium = s(18, 26, FontWeight.Medium),            // Card title
    titleSmall = s(16, 24, FontWeight.Medium),
    bodyLarge = s(18, 27, FontWeight.Normal),              // Article / tour body
    bodyMedium = s(16, 24, FontWeight.Normal),             // Body
    bodySmall = s(14, 20, FontWeight.Normal),              // Helper / caption
    labelLarge = s(17, 24, FontWeight.Medium),             // Button
    labelMedium = s(14, 20, FontWeight.Medium),            // Labels, chips, nav
    labelSmall = s(12, 16, FontWeight.Medium),
)

object KTextExtras {
    val WelcomeHero = s(34, 42, FontWeight.Medium, -0.03)
    val Wordmark = s(18, 24, FontWeight.Bold, 0.14)
    val OtpDigit = s(28, 34, FontWeight.Medium)
    val ArticleLarge = s(22, 33, FontWeight.Normal)
    val ArticleXL = s(26, 39, FontWeight.Normal)
}
