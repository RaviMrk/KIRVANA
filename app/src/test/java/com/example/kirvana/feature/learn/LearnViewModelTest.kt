package com.example.kirvana.feature.learn

import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.content.MockContentRepository
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.testutil.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LearnViewModelTest {

    @get:Rule val mainRule = MainDispatcherRule()

    /** Records every query that actually reached the repository. */
    private class CountingRepo(
        private val delegate: ContentRepository = MockContentRepository(latencyMs = 800),
    ) : ContentRepository by delegate {
        val queries = mutableListOf<String>()
        override suspend fun list(query: String, category: Category): List<ContentItem> {
            queries += query
            return delegate.list(query, category)
        }
    }

    private fun TestScope.subscribe(vm: LearnViewModel) {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
    }

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun initialLoad_goesFromLoadingToContent_withFeaturedFirst() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)

        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        val state = vm.uiState.value
        assertTrue("expected Content but was $state", state is LearnUiState.Content)
        state as LearnUiState.Content
        assertEquals("bp-explained", state.featured?.id)
        assertTrue(state.rows.isNotEmpty())
        assertTrue(state.rows.none { it.id == "bp-explained" })
    }

    @Test
    fun noMatchingQuery_showsLoadingThenEmpty() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)

        vm.onQueryChange("potassium smoothie")
        advance(150)
        assertTrue("old results stay while typing", vm.uiState.value is LearnUiState.Content)

        advance(200) // debounce (300ms) has now elapsed
        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        assertEquals(LearnUiState.Empty("potassium smoothie", Category.ALL), vm.uiState.value)
    }

    @Test
    fun emptyCategory_withBlankQuery_showsEmpty() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)

        vm.onCategorySelect(Category.MENTAL_WELLBEING)
        runCurrent()
        assertEquals(Category.MENTAL_WELLBEING, vm.category.value)
        assertEquals(LearnUiState.Loading, vm.uiState.value)

        advance(800)
        assertEquals(LearnUiState.Empty("", Category.MENTAL_WELLBEING), vm.uiState.value)
    }

    @Test
    fun debounce_collapsesRapidTyping_intoOneLoad() = runTest {
        val repo = CountingRepo()
        val vm = LearnViewModel(repo)
        subscribe(vm)
        advance(800)

        listOf("p", "po", "pot", "pota", "potas", "potassium").forEach {
            vm.onQueryChange(it)
            advance(100)
        }
        advance(300 + 800)

        assertEquals(listOf("", "potassium"), repo.queries)
        val state = vm.uiState.value as LearnUiState.Content
        assertTrue((listOfNotNull(state.featured) + state.rows).any { it.id == "potassium-foods" })
    }

    @Test
    fun clearSearch_resetsQuery_andReloadsImmediately() = runTest {
        val vm = LearnViewModel(MockContentRepository(latencyMs = 800))
        subscribe(vm)
        advance(800)
        vm.onQueryChange("potassium smoothie")
        advance(300 + 800)
        assertTrue(vm.uiState.value is LearnUiState.Empty)

        vm.clearSearch()
        assertEquals("", vm.query.value)
        runCurrent()
        assertEquals(LearnUiState.Loading, vm.uiState.value)
        advance(800)
        assertTrue(vm.uiState.value is LearnUiState.Content)
    }

    @Test
    fun resubscribingAfterTimeoutWithUnchangedInputs_doesNotReloadOrShowLoading() = runTest {
        val repo = CountingRepo()
        val vm = LearnViewModel(repo)
        val seen = mutableListOf<LearnUiState>()
        val first = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advance(800)
        assertTrue(vm.uiState.value is LearnUiState.Content)
        assertEquals(1, repo.queries.size)

        first.cancel() // e.g. user opened an article
        advance(6_000) // beyond WhileSubscribed(5_000): upstream is torn down

        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect { seen += it } }
        advance(2_000)

        assertTrue("no Loading on return, saw $seen", seen.none { it == LearnUiState.Loading })
        assertTrue(vm.uiState.value is LearnUiState.Content)
        assertEquals("no second repository call", 1, repo.queries.size)
    }
}
