package com.example.kirvana.feature.entry

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.StateFlow

/**
 * Holds the value-tour page index (0-based). It is the single source of truth for the pager, the "N of 3" text,
 * the progress bars, Skip/Back visibility and the CTA label. Saved in [SavedStateHandle] so it survives process death.
 */
class OnboardingViewModel(
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    val page: StateFlow<Int> = savedStateHandle.getStateFlow(KEY_PAGE, 0)

    val isLast: Boolean
        get() = page.value == PAGE_COUNT - 1

    fun next() = setPage(page.value + 1)

    fun back() = setPage(page.value - 1)

    /** Called when the user's swipe settles on [index]. */
    fun onPageSettled(index: Int) = setPage(index)

    private fun setPage(index: Int) {
        savedStateHandle[KEY_PAGE] = index.coerceIn(0, PAGE_COUNT - 1)
    }

    companion object {
        const val PAGE_COUNT = 3
        const val KEY_PAGE = "tour_page"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { OnboardingViewModel(createSavedStateHandle()) }
        }
    }
}
