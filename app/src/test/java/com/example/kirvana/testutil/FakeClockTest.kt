package com.example.kirvana.testutil

import com.example.kirvana.core.Clock
import org.junit.Assert.assertEquals
import org.junit.Test

class FakeClockTest {

    @Test
    fun startsAtGivenTime() {
        val clock: Clock = FakeClock(nowMs = 1_000L)
        assertEquals(1_000L, clock.now())
    }

    @Test
    fun defaultsToZero() {
        assertEquals(0L, FakeClock().now())
    }

    @Test
    fun advanceMovesTimeForward() {
        val clock = FakeClock()
        clock.advance(60_000L)
        clock.advance(500L)
        assertEquals(60_500L, clock.now())
    }

    @Test
    fun nowMsIsWritable() {
        val clock = FakeClock()
        clock.nowMs = 42L
        assertEquals(42L, clock.now())
    }
}
