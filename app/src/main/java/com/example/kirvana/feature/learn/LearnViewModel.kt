package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.transformLatest

sealed interface LearnUiState {
    data object Loading : LearnUiState
    data class Content(val featured: ContentItem?, val rows: List<ContentItem>) : LearnUiState
    data class Empty(val query: String, val category: Category) : LearnUiState
}

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class LearnViewModel(private val content: ContentRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _category = MutableStateFlow(Category.ALL)
    val category: StateFlow<Category> = _category.asStateFlow()

    /** Typing settles after 300ms. A blank query (first load, or after clearing) applies right away. */
    private val settledQuery: Flow<String> = _query
        .debounce { typed -> if (typed.isBlank()) 0L else SEARCH_DEBOUNCE_MS }
        .map { it.trim() }
        .distinctUntilChanged()

    /**
     * Last settled result and the (query, category) it belongs to. When the upstream restarts after the screen
     * was away (WhileSubscribed timeout), unchanged inputs replay this instead of flashing Loading and reloading.
     */
    private var cached: Pair<Pair<String, Category>, LearnUiState>? = null

    val uiState: StateFlow<LearnUiState> = combine(settledQuery, _category) { q, c -> q to c }
        .transformLatest { key ->
            val (q, c) = key
            cached?.takeIf { it.first == key }?.let { emit(it.second); return@transformLatest }
            emit(LearnUiState.Loading)
            val result = toLearnUiState(q, c, content.list(q, c))
            cached = key to result
            emit(result)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), LearnUiState.Loading)

    fun onQueryChange(value: String) { _query.value = value }

    fun onCategorySelect(value: Category) { _category.value = value }

    fun clearSearch() { _query.value = "" }

    companion object {
        const val SEARCH_DEBOUNCE_MS = 300L

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { LearnViewModel(appContainer().content) }
        }
    }
}

internal fun toLearnUiState(query: String, category: Category, items: List<ContentItem>): LearnUiState {
    if (items.isEmpty()) return LearnUiState.Empty(query, category)
    val featured = items.firstOrNull { it.featured }
    return LearnUiState.Content(featured = featured, rows = items.filterNot { it.id == featured?.id })
}
