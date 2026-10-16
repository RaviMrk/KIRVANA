package com.example.kirvana.feature.entry

import androidx.lifecycle.SavedStateHandle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnboardingViewModelTest {

    private fun vm(handle: SavedStateHandle = SavedStateHandle()) = OnboardingViewModel(handle)

    @Test
    fun startsOnFirstPage_notLast() {
        val vm = vm()
        assertEquals(0, vm.page.value)
        assertFalse(vm.isLast)
    }

    @Test
    fun next_advancesOnePage() {
        val vm = vm()
        vm.next()
        assertEquals(1, vm.page.value)
        assertFalse(vm.isLast)
    }

    @Test
    fun next_twice_reachesLastPage() {
        val vm = vm()
        vm.next(); vm.next()
        assertEquals(2, vm.page.value)
        assertTrue(vm.isLast)
    }

    @Test
    fun next_onLastPage_staysOnLastPage() {
        val vm = vm()
        repeat(5) { vm.next() }
        assertEquals(OnboardingViewModel.PAGE_COUNT - 1, vm.page.value)
    }

    @Test
    fun back_goesToPreviousPage() {
        val vm = vm()
        vm.next(); vm.next()
        vm.back()
        assertEquals(1, vm.page.value)
    }

    @Test
    fun back_onFirstPage_staysOnFirstPage() {
        val vm = vm()
        vm.back()
        assertEquals(0, vm.page.value)
    }

    @Test
    fun onPageSettled_followsSwipes_andClampsOutOfRange() {
        val vm = vm()
        vm.onPageSettled(2)
        assertEquals(2, vm.page.value)
        vm.onPageSettled(9)
        assertEquals(2, vm.page.value)
        vm.onPageSettled(-1)
        assertEquals(0, vm.page.value)
    }

    @Test
    fun page_isPersistedInSavedStateHandle() {
        val handle = SavedStateHandle()
        vm(handle).next()
        assertEquals(1, handle.get<Int>(OnboardingViewModel.KEY_PAGE))

        val restored = vm(SavedStateHandle(mapOf(OnboardingViewModel.KEY_PAGE to 2)))
        assertEquals(2, restored.page.value)
        assertTrue(restored.isLast)
    }
}
