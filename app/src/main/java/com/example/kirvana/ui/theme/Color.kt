package com.example.kirvana.ui.theme

import androidx.compose.ui.graphics.Color

/** KIRVANA colour tokens (README "Colours"). Contrast ratios are against white. */
object KColors {
    val Primary = Color(0xFF2D6BEA)             // 4.8:1 — links, selected states, focus
    val PrimaryPressed = Color(0xFF1F55C4)
    val PrimaryContainer = Color(0xFFE3ECFD)    // illustration discs, tinted surfaces
    val PrimaryContainerAlt = Color(0xFFEEF3FE) // second stripe in image placeholders
    val Accent = Color(0xFFC8102E)              // 5.9:1 — emphasis only ("Featured")
    val AccentContainer = Color(0xFFFBE9EC)
    val Ink = Color(0xFF1C1F26)                 // 16.7:1 — text, primary button fill
    val InkDeep = Color(0xFF16181D)             // device frame (mock only)
    val OnSurfaceVariant = Color(0xFF444B59)    // 8.8:1 — secondary/helper text; nothing lighter for text
    val Outline = Color(0xFF6B7280)             // 4.8:1 — UI borders
    val FieldBorder = Color(0xFF8C93A0)         // default field / chip / secondary button border
    val OutlineVariant = Color(0xFFD5DAE3)      // dividers, inactive progress (decorative)
    val Surface = Color(0xFFFFFFFF)
    val ScreenBackground = Color(0xFFF5F6FC)
    val Success = Color(0xFF1E7B4A)
    val SuccessContainer = Color(0xFFE4F3EA)
    val Warning = Color(0xFF8A5300)
    val WarningContainer = Color(0xFFFFF2D9)
    val Error = Color(0xFFB3261E)
    val ErrorContainer = Color(0xFFFCE9E7)
    val DisabledContainer = Color(0xFFE4E7EC)
    val OnDisabled = Color(0xFF5B6270)          // 5.0:1 on DisabledContainer
    val Scrim = Color(0x8C1A1F2B)               // rgba(26,31,43,.55) — modal sheet scrim
}
