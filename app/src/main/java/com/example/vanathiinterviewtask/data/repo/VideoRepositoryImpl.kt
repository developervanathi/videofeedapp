package com.example.vanathiinterviewtask.data.repo

import com.example.vanathiinterviewtask.data.api.PexelsApiService
import com.example.vanathiinterviewtask.data.api.safeApiCall
import com.example.vanathiinterviewtask.data.mapper.VideoMapper
import com.example.vanathiinterviewtask.domain.model.Result
import com.example.vanathiinterviewtask.domain.model.VideoPage
import com.example.vanathiinterviewtask.domain.repository.VideoRepository
import javax.inject.Inject

/**
 * Concrete implementation of [com.example.vanathiinterviewtask.domain.repository.VideoRepository].
 * Lives in the data layer and depends on [com.example.vanathiinterviewtask.data.api.PexelsApiService].
 */
class VideoRepositoryImpl @Inject constructor(
    private val apiService: PexelsApiService
) : VideoRepository {

    override suspend fun getPopularVideos(page: Int, perPage: Int): Result<VideoPage> {
        return when (val result = safeApiCall { apiService.getPopularVideos(perPage, page) }) {
            is Result.Success -> Result.Success(VideoMapper.mapResponseToPage(result.data))
            is Result.Error -> Result.Error(result.message)
        }
    }
}