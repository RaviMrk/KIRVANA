package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VideoViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun TestScope.loadedVm(): VideoViewModel {
        val vm = VideoViewModel("gentle-exercises", MockContentRepository(latencyMs = 0), BookmarkStore())
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        runCurrent()
        return vm
    }

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun captionsAreOnByDefault_andToggle() = runTest {
        val vm = loadedVm()
        assertEquals(270, vm.uiState.value.durationSec)
        assertTrue(vm.uiState.value.captionsOn)
        assertFalse(vm.uiState.value.playing)

        vm.toggleCaptions()
        runCurrent()
        assertFalse(vm.uiState.value.captionsOn)
    }

    @Test
    fun ticker_advancesOneSecondPerSecond_andPauseStopsIt() = runTest {
        val vm = loadedVm()
        vm.togglePlay()
        runCurrent()
        advance(3_000)
        assertEquals(3, vm.uiState.value.positionSec)
        assertTrue(vm.uiState.value.playing)

        vm.togglePlay()
        runCurrent()
        advance(5_000)
        assertEquals(3, vm.uiState.value.positionSec)
        assertFalse(vm.uiState.value.playing)
    }

    @Test
    fun ticker_stopsAtDuration() = runTest {
        val vm = loadedVm()
        vm.seekTo(268)
        runCurrent()
        vm.togglePlay()
        runCurrent()
        advance(2_000)
        assertEquals(270, vm.uiState.value.positionSec)
        assertFalse(vm.uiState.value.playing)

        advance(5_000)
        assertEquals(270, vm.uiState.value.positionSec)

        vm.togglePlay() // replay from the start
        runCurrent()
        assertEquals(0, vm.uiState.value.positionSec)
        assertTrue(vm.uiState.value.playing)
        vm.pause()
        runCurrent()
    }

    @Test
    fun currentLine_at72s_isSitTall() = runTest {
        val vm = loadedVm()
        vm.seekTo(72)
        runCurrent()
        val state = vm.uiState.value
        assertEquals("Sit tall and raise both arms slowly.", state.currentLine?.text)
        assertEquals(state.video!!.transcript.indexOfFirst { it.atSec == 72 }, state.currentLineIndex)
        assertEquals("1:12 / 4:30", state.timeLabel)
    }

    @Test
    fun seekTo_jumpsAndClamps() = runTest {
        val vm = loadedVm()
        vm.seekTo(58)
        runCurrent()
        assertEquals("Breathe in through your nose.", vm.uiState.value.currentLine?.text)
        vm.seekTo(-10)
        runCurrent()
        assertEquals(0, vm.uiState.value.positionSec)
        vm.seekTo(10_000)
        runCurrent()
        assertEquals(270, vm.uiState.value.positionSec)
    }

    @Test
    fun toggleTranscript_flipsExpanded() = runTest {
        val vm = loadedVm()
        assertTrue(vm.uiState.value.transcriptExpanded)
        vm.toggleTranscript()
        runCurrent()
        assertFalse(vm.uiState.value.transcriptExpanded)
    }

    @Test
    fun formatClock_formatsMinutesAndSeconds() {
        assertEquals("0:00", formatClock(0))
        assertEquals("0:58", formatClock(58))
        assertEquals("1:12", formatClock(72))
        assertEquals("4:30", formatClock(270))
    }
}
