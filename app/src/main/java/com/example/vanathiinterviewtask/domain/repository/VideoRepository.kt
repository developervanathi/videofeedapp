package com.example.vanathiinterviewtask.domain.repository

import com.example.vanathiinterviewtask.domain.model.Result
import com.example.vanathiinterviewtask.domain.model.VideoPage

/**
 * Repository contract defined in the domain layer.
 * The data layer provides the implementation; the domain layer owns the interface.
 */
interface VideoRepository {
    suspend fun getPopularVideos(page: Int, perPage: Int = 10): Result<VideoPage>
}