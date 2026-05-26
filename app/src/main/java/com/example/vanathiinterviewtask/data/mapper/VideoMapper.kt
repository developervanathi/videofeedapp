package com.example.vanathiinterviewtask.data.mapper


import com.example.vanathiinterviewtask.data.dto.PopularVideosResponseDto
import com.example.vanathiinterviewtask.data.dto.VideoDto
import com.example.vanathiinterviewtask.domain.model.Video
import com.example.vanathiinterviewtask.domain.model.VideoPage

/**
 * Maps API DTOs into domain models. The domain layer never sees raw DTOs.
 */
object VideoMapper {

    fun mapResponseToPage(dto: PopularVideosResponseDto): VideoPage {
        return VideoPage(
            videos = dto.videos.mapNotNull { mapVideoDto(it) },
            currentPage = dto.page,
            totalResults = dto.totalResults,
            hasNextPage = dto.videos.size >= dto.perPage
        )
    }

    private fun mapVideoDto(dto: VideoDto): Video? {
        val videoUrl = VideoFileSelector.selectBestVideoUrl(dto.videoFiles) ?: return null
        return Video(
            id = dto.id,
            width = dto.width,
            height = dto.height,
            duration = dto.duration,
            thumbnailUrl = dto.image.orEmpty(),
            videoUrl = videoUrl,
            authorName = dto.user?.name.orEmpty(),
            pexelsUrl = dto.url.orEmpty()
        )
    }
}