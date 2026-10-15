package com.example.kirvana.core

/** Wall-clock source. Inject it so tests can control time with FakeClock. */
interface Clock {
    /** Milliseconds since the Unix epoch. */
    fun now(): Long
}

object SystemClock : Clock {
    override fun now(): Long = System.currentTimeMillis()
}
