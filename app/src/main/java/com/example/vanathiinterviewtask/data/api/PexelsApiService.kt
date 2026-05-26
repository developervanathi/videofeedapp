package com.example.vanathiinterviewtask.data.api


import com.example.vanathiinterviewtask.data.dto.PopularVideosResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface PexelsApiService {

    @GET("videos/popular")
    suspend fun getPopularVideos(
        @Query("per_page") perPage: Int = 10,
        @Query("page") page: Int = 1
    ): Response<PopularVideosResponseDto>
}