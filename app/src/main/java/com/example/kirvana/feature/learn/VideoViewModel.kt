package com.example.kirvana.feature.learn

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.kirvana.data.content.ContentRepository
import com.example.kirvana.data.model.TranscriptLine
import com.example.kirvana.data.model.Video
import com.example.kirvana.di.appContainer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** 72 → "1:12". */
internal fun formatClock(sec: Int): String = "%d:%02d".format(sec / 60, sec % 60)

data class VideoUiState(
    val video: Video? = null,
    val positionSec: Int = 0,
    val playing: Boolean = false,
    val captionsOn: Boolean = true,
    val transcriptExpanded: Boolean = true,
    val bookmarked: Boolean = false,
) {
    val durationSec: Int get() = video?.durationSec ?: 0

    /** Index of the last transcript line with atSec ≤ position, or -1. */
    val currentLineIndex: Int get() = video?.transcript?.indexOfLast { it.atSec <= positionSec } ?: -1

    val currentLine: TranscriptLine? get() = video?.transcript?.getOrNull(currentLineIndex)

    val timeLabel: String get() = "${formatClock(positionSec)} / ${formatClock(durationSec)}"
}

/** Mock player: no media library. A coroutine ticker adds 1s per 1000ms while playing. */
class VideoViewModel internal constructor(
    private val id: String,
    private val content: ContentRepository,
    private val bookmarks: BookmarkStore = Bookmarks,
) : ViewModel() {

    private val _state = MutableStateFlow(VideoUiState())
    private var ticker: Job? = null

    val uiState: StateFlow<VideoUiState> =
        combine(_state, bookmarks.ids) { s, ids -> s.copy(bookmarked = id in ids) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VideoUiState())

    init {
        viewModelScope.launch {
            val video = content.video(id)
            _state.update { it.copy(video = video) }
        }
    }

    fun togglePlay() = if (_state.value.playing) pause() else play()

    fun play() {
        val s = _state.value
        if (s.video == null || s.playing) return
        if (s.positionSec >= s.durationSec) _state.update { it.copy(positionSec = 0) }
        _state.update { it.copy(playing = true) }
        ticker?.cancel()
        ticker = viewModelScope.launch {
            while (_state.value.positionSec < _state.value.durationSec) {
                delay(1_000)
                _state.update { it.copy(positionSec = (it.positionSec + 1).coerceAtMost(it.durationSec)) }
            }
            _state.update { it.copy(playing = false) }
        }
    }

    fun pause() {
        ticker?.cancel()
        ticker = null
        _state.update { it.copy(playing = false) }
    }

    fun seekTo(sec: Int) = _state.update { it.copy(positionSec = sec.coerceIn(0, it.durationSec)) }

    fun toggleCaptions() = _state.update { it.copy(captionsOn = !it.captionsOn) }

    fun toggleTranscript() = _state.update { it.copy(transcriptExpanded = !it.transcriptExpanded) }

    fun toggleBookmark() = bookmarks.toggle(id)

    fun undoBookmark() = bookmarks.remove(id)

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                VideoViewModel(
                    id = checkNotNull(createSavedStateHandle().get<String>("id")) { "video route needs an id" },
                    content = appContainer().content,
                )
            }
        }
    }
}
