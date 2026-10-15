package com.example.kirvana.data.prefs

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.kirvana.data.model.TextSize
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DataStoreReadingPrefsTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @After
    fun reset() = runBlocking { DataStoreReadingPrefs(context).setTextSize(TextSize.DEFAULT) }

    @Test
    fun persistsAcrossInstances() = runBlocking {
        DataStoreReadingPrefs(context).setTextSize(TextSize.EXTRA_LARGE)
        assertEquals(TextSize.EXTRA_LARGE, DataStoreReadingPrefs(context).textSize.first())
    }
}
