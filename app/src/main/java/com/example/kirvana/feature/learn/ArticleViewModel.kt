package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Article
import com.example.kirvana.data.model.Category
import com.example.kirvana.data.model.ContentItem
import com.example.kirvana.data.model.TextSize
import com.example.kirvana.data.prefs.ReadingPrefsRepository
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ArticleUiState(
    val article: Article? = null,
    val related: List<ContentItem> = emptyList(),
    val bookmarked: Boolean = false,
    val textSize: TextSize = TextSize.DEFAULT,
)

class ArticleViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val readingPrefs: ReadingPrefsRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val loaded = MutableStateFlow<Pair<Article, List<ContentItem>>?>(null)

    init {
        viewModelScope.launch {
            loaded.value = coroutineScope {
                val article = async { content.article(id) }
                val all = async { content.list("", Category.ALL) }
                val a = article.await()
                val items = all.await()
                a to a.relatedIds.mapNotNull { rid -> items.firstOrNull { it.id == rid } }
            }
        }
    }

    val uiState: StateFlow<ArticleUiState> =
        combine(loaded, bookmarks.ids, readingPrefs.textSize) { l, ids, size ->
            ArticleUiState(
                article = l?.first,
                related = l?.second.orEmpty(),
                bookmarked = id in ids,
                textSize = size,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ArticleUiState())

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    /** Applies live (the sheet's preview re-flows right away) and persists for all articles. */
    fun setTextSize(size: TextSize) {
        viewModelScope.launch { readingPrefs.setTextSize(size) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = appContainer()
                ArticleViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "article route needs an id" },
                    content = container.content,
                    readingPrefs = container.readingPrefs,
                )
            }
        }
    }
}
