package com.example.kirvana.core

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {

    @Test
    fun zeroScaleMeansAnimationsOff() {
        assertFalse(isAnimatorScaleEnabled(0f))
    }

    @Test
    fun anyOtherScaleMeansAnimationsOn() {
        assertTrue(isAnimatorScaleEnabled(1f))
        assertTrue(isAnimatorScaleEnabled(0.5f))
        assertTrue(isAnimatorScaleEnabled(10f))
    }
}
