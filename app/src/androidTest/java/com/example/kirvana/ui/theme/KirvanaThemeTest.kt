package com.example.kirvana.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class KirvanaThemeTest {

    @get:Rule
    val rule = createComposeRule()

    @Test
    fun providesBrandColoursAndType() {
        var primary = Color.Unspecified
        var background = Color.Unspecified
        var sheetColour = Color.Unspecified
        lateinit var bodyLarge: TextStyle
        lateinit var headlineLarge: TextStyle

        rule.setContent {
            KirvanaTheme {
                primary = MaterialTheme.colorScheme.primary
                background = MaterialTheme.colorScheme.background
                sheetColour = MaterialTheme.colorScheme.surfaceContainerLow
                bodyLarge = MaterialTheme.typography.bodyLarge
                headlineLarge = MaterialTheme.typography.headlineLarge
            }
        }

        rule.runOnIdle {
            assertEquals(Color(0xFF2D6BEA), primary)
            assertEquals(Color(0xFFF5F6FC), background)
            assertEquals(Color(0xFFFFFFFF), sheetColour)
            assertEquals(18.sp, bodyLarge.fontSize)
            assertEquals(27.sp, bodyLarge.lineHeight)
            assertEquals(FontWeight.Normal, bodyLarge.fontWeight)
            assertEquals(Inter, bodyLarge.fontFamily)
            assertEquals(28.sp, headlineLarge.fontSize)
            assertEquals(FontWeight.Medium, headlineLarge.fontWeight)
        }
    }

    @Test
    fun inkDeepTokenExists() {
        assertEquals(Color(0xFF16181D), KColors.InkDeep)
    }
}
