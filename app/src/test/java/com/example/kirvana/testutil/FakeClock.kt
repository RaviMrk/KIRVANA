package com.example.kirvana.testutil

import com.example.kirvana.core.Clock

/** Manually driven clock for JVM tests. Independent of coroutine virtual time. */
class FakeClock(var nowMs: Long = 0L) : Clock {
    override fun now(): Long = nowMs
    fun advance(ms: Long) {
        nowMs += ms
    }
}
