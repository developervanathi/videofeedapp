package com.example.vanathiinterviewtask.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.vanathiinterviewtask.domain.GetPopularVideosUseCase
import com.example.vanathiinterviewtask.domain.model.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the video feed screen.
 *
 * Responsibilities:
 * - Orchestrates initial video load and pagination via [GetPopularVideosUseCase]
 * - Guards against duplicate pagination requests
 * - Exposes a single immutable [VideoFeedUiState] flow to the UI
 * - Does not reference any Android UI classes directly
 */
@HiltViewModel
class VideoFeedViewModel @Inject constructor(
    private val getPopularVideosUseCase: GetPopularVideosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(VideoFeedUiState())
    val uiState: StateFlow<VideoFeedUiState> = _uiState.asStateFlow()

    private var currentPage = 1
    private var paginationJob: Job? = null
    private val loadedVideoIds = mutableSetOf<Int>()

    init {
        loadInitialVideos()
    }

    // -------------------------------------------------------------------------
    // Initial load
    // -------------------------------------------------------------------------

    fun loadInitialVideos() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isInitialLoading = true,
                    initialError = null,
                    videos = emptyList()
                )
            }
            loadedVideoIds.clear()
            currentPage = 1

            when (val result = getPopularVideosUseCase(page = currentPage)) {
                is Result.Success -> {
                    val newVideos = result.data.videos.filter { loadedVideoIds.add(it.id) }
                    currentPage++
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            videos = newVideos,
                            hasReachedEnd = !result.data.hasNextPage,
                            currentVisibleIndex = 0,
                            isPlaying = true
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isInitialLoading = false,
                            initialError = result.message
                        )
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Pagination
    // -------------------------------------------------------------------------

    fun loadMoreVideos() {
        val state = _uiState.value
        // Guard: do not paginate if already loading, reached end, or initial error
        if (state.isPaginationLoading || state.hasReachedEnd || state.isInitialLoading) return
        if (paginationJob?.isActive == true) return

        paginationJob = viewModelScope.launch {
            _uiState.update { it.copy(isPaginationLoading = true, paginationError = null) }

            when (val result = getPopularVideosUseCase(page = currentPage)) {
                is Result.Success -> {
                    // De-duplicate: only add videos whose IDs we haven't seen yet
                    val uniqueNewVideos = result.data.videos.filter { loadedVideoIds.add(it.id) }
                    currentPage++
                    _uiState.update {
                        it.copy(
                            isPaginationLoading = false,
                            videos = it.videos + uniqueNewVideos,
                            hasReachedEnd = !result.data.hasNextPage
                        )
                    }
                }

                is Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isPaginationLoading = false,
                            paginationError = result.message
                        )
                    }
                }
            }
        }
    }

    fun retryPagination() {
        _uiState.update { it.copy(paginationError = null) }
        loadMoreVideos()
    }

    // -------------------------------------------------------------------------
    // Visible index & playback control
    // -------------------------------------------------------------------------

    fun onVideoVisible(index: Int) {
        if (index == _uiState.value.currentVisibleIndex) return
        _uiState.update {
            it.copy(
                currentVisibleIndex = index,
                isPlaying = true,
                playbackProgress = 0f,
                bufferedProgress = 0f,
                videoDurationMs = 0L,
                currentPositionMs = 0L,
                isBuffering = false,
                videoPlaybackError = null
            )
        }
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    // -------------------------------------------------------------------------
    // Progress & seek
    // -------------------------------------------------------------------------

    fun onProgressUpdate(positionMs: Long, durationMs: Long, bufferedFraction: Float) {
        if (durationMs <= 0L) return
        _uiState.update {
            it.copy(
                currentPositionMs = positionMs,
                videoDurationMs = durationMs,
                playbackProgress = positionMs.toFloat() / durationMs.toFloat(),
                bufferedProgress = bufferedFraction
            )
        }
    }

    fun onSeek(fraction: Float) {
        val durationMs = _uiState.value.videoDurationMs
        if (durationMs <= 0L) return
        val seekPositionMs = (fraction * durationMs).toLong()
        _uiState.update {
            it.copy(
                playbackProgress = fraction,
                currentPositionMs = seekPositionMs
            )
        }
    }

    // -------------------------------------------------------------------------
    // Buffering & error
    // -------------------------------------------------------------------------

    fun onBufferingChanged(isBuffering: Boolean) {
        _uiState.update { it.copy(isBuffering = isBuffering) }
    }

    fun onPlaybackError(message: String) {
        _uiState.update { it.copy(videoPlaybackError = message, isPlaying = false) }
    }

    fun clearPlaybackError() {
        _uiState.update { it.copy(videoPlaybackError = null) }
    }
}