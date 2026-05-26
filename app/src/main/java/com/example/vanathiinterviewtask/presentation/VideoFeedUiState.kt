package com.example.vanathiinterviewtask.presentation

import com.example.vanathiinterviewtask.domain.model.Video

/**
 * Represents the complete UI state for the video feed screen.
 * The UI is entirely driven by this state object.
 */
data class VideoFeedUiState(
    // Feed data
    val videos: List<Video> = emptyList(),

    // Initial load states
    val isInitialLoading: Boolean = false,
    val initialError: String? = null,

    // Pagination states
    val isPaginationLoading: Boolean = false,
    val paginationError: String? = null,
    val hasReachedEnd: Boolean = false,

    // Currently visible video index
    val currentVisibleIndex: Int = 0,

    // Playback state for the current video
    val isPlaying: Boolean = true,

    // Progress state (0f..1f)
    val playbackProgress: Float = 0f,
    val bufferedProgress: Float = 0f,
    val videoDurationMs: Long = 0L,
    val currentPositionMs: Long = 0L,

    // Video-level error
    val videoPlaybackError: String? = null,
    val isBuffering: Boolean = false
) {
    val showEmptyState: Boolean
        get() = !isInitialLoading && initialError == null && videos.isEmpty()

    val showVideoList: Boolean
        get() = videos.isNotEmpty()
}