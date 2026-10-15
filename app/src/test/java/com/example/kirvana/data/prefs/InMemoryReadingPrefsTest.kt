package com.example.kirvana.data.prefs

import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class InMemoryReadingPrefsTest {

    @Test
    fun defaultsToDefaultAndRemembersChoice() = runTest {
        val prefs = InMemoryReadingPrefs()
        assertEquals(TextSize.DEFAULT, prefs.textSize.first())
        prefs.setTextSize(TextSize.LARGE)
        assertEquals(TextSize.LARGE, prefs.textSize.first())
    }
}
