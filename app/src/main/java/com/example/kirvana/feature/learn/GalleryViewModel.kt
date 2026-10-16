package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.Gallery
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GalleryUiState(val gallery: Gallery? = null, val bookmarked: Boolean = false)

class GalleryViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val gallery = MutableStateFlow<Gallery?>(null)

    init {
        viewModelScope.launch { gallery.value = content.gallery(id) }
    }

    val uiState: StateFlow<GalleryUiState> =
        combine(gallery, bookmarks.ids) { g, ids -> GalleryUiState(gallery = g, bookmarked = id in ids) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GalleryUiState())

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                GalleryViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "gallery route needs an id" },
                    content = appContainer().content,
                )
            }
        }
    }
}
