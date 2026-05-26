package com.example.vanathiinterviewtask.domain

import com.example.vanathiinterviewtask.domain.model.Result
import com.example.vanathiinterviewtask.domain.model.VideoPage
import com.example.vanathiinterviewtask.domain.repository.VideoRepository
import javax.inject.Inject

/**
 * Use case for fetching a page of popular videos.
 * Encapsulates the business rule of which page / page-size to request.
 */
class GetPopularVideosUseCase @Inject constructor(
    private val repository: VideoRepository
) {
    companion object {
        const val DEFAULT_PER_PAGE = 10
    }

    suspend operator fun invoke(page: Int): Result<VideoPage> {
        require(page >= 1) { "Page must be >= 1" }
        return repository.getPopularVideos(page = page, perPage = DEFAULT_PER_PAGE)
    }
}