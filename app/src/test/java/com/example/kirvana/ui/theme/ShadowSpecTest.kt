package com.example.kirvana.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ShadowSpecTest {

    @Test
    fun featureShadowMatchesSpec() {
        assertEquals(KShadowSpec(12.dp, 32.dp, Color(0xFF1E3C8C).copy(alpha = 0.12f)), KShadow.Feature.spec())
    }

    @Test
    fun blueFeatureShadowMatchesSpec() {
        assertEquals(KShadowSpec(12.dp, 32.dp, Color(0xFF2D6BEA).copy(alpha = 0.30f)), KShadow.BlueFeature.spec())
    }

    @Test
    fun bottomNavShadowCastsUpwards() {
        assertEquals(KShadowSpec((-4).dp, 20.dp, Color(0xFF1E3C8C).copy(alpha = 0.08f)), KShadow.BottomNav.spec())
    }

    @Test
    fun smallShadowMatchesSpec() {
        assertEquals(KShadowSpec(2.dp, 8.dp, Color(0xFF1B3A6B).copy(alpha = 0.12f)), KShadow.Small.spec())
    }
}
