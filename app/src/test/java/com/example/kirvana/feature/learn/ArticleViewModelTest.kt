package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.data.prefs.InMemoryReadingPrefs
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ArticleViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    private fun TestScope.vm(
        prefs: ReadingPrefsRepository = InMemoryReadingPrefs(),
        store: BookmarkStore = BookmarkStore(),
    ): ArticleViewModel {
        val vm = ArticleViewModel("bp-explained", MockContentRepository(latencyMs = 0), prefs, store)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        return vm
    }

    @Test
    fun loadsArticle_relatedItems_andDefaults() = runTest {
        val state = vm().uiState.value
        assertEquals("Blood pressure, explained", state.article?.shortTitle)
        assertEquals(listOf("bp-at-home"), state.related.map { it.id })
        assertFalse(state.bookmarked)
        assertEquals(TextSize.DEFAULT, state.textSize)
    }

    @Test
    fun toggleBookmark_savesAndUnsaves_andUndoRemoves() = runTest {
        val store = BookmarkStore()
        val vm = vm(store = store)

        vm.toggleBookmark()
        advanceUntilIdle()
        assertTrue(vm.uiState.value.bookmarked)
        assertTrue("bp-explained" in store.ids.value)

        vm.undoBookmark()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.bookmarked)

        vm.toggleBookmark(); vm.toggleBookmark()
        advanceUntilIdle()
        assertFalse(vm.uiState.value.bookmarked)
    }

    @Test
    fun bookmark_survivesViewModelRecreation() = runTest {
        val store = BookmarkStore()
        vm(store = store).toggleBookmark()
        advanceUntilIdle()
        assertTrue(vm(store = store).uiState.value.bookmarked)
    }

    @Test
    fun setTextSize_updatesStateAndPersists() = runTest {
        val prefs = InMemoryReadingPrefs()
        val vm = vm(prefs = prefs)

        vm.setTextSize(TextSize.LARGE)
        advanceUntilIdle()

        assertEquals(TextSize.LARGE, vm.uiState.value.textSize)
        assertEquals(TextSize.LARGE, prefs.textSize.first())
        assertEquals(TextSize.LARGE, vm(prefs = prefs).uiState.value.textSize)
    }
}
