package com.example.kirvana.feature.learn

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Saved content ids. In-memory only; lives as long as the process (survives navigation). */
internal open class BookmarkStore {
    private val _ids = MutableStateFlow<Set<String>>(emptySet())
    val ids: StateFlow<Set<String>> = _ids.asStateFlow()

    fun toggle(id: String) = _ids.update { if (id in it) it - id else it + id }

    fun remove(id: String) = _ids.update { it - id }
}

/** Process-wide store shared by Article, Video and Gallery. Tests pass a fresh BookmarkStore(). */
internal object Bookmarks : BookmarkStore()
