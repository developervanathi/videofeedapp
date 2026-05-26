package com.example.vanathiinterviewtask.data.dto

import com.google.gson.annotations.SerializedName

/**
 * Top-level response from GET /videos/popular
 */
data class PopularVideosResponseDto(
    @SerializedName("page") val page: Int,
    @SerializedName("per_page") val perPage: Int,
    @SerializedName("total_results") val totalResults: Int,
    @SerializedName("url") val url: String?,
    @SerializedName("videos") val videos: List<VideoDto>
)

data class VideoDto(
    @SerializedName("id") val id: Int,
    @SerializedName("width") val width: Int,
    @SerializedName("height") val height: Int,
    @SerializedName("url") val url: String?,
    @SerializedName("image") val image: String?,
    @SerializedName("duration") val duration: Int,
    @SerializedName("user") val user: UserDto?,
    @SerializedName("video_files") val videoFiles: List<VideoFileDto>,
    @SerializedName("video_pictures") val videoPictures: List<VideoPictureDto>
)

data class VideoFileDto(
    @SerializedName("id") val id: Int,
    @SerializedName("quality") val quality: String?,  // "hd", "sd", "uhd"
    @SerializedName("file_type") val fileType: String?,
    @SerializedName("width") val width: Int?,
    @SerializedName("height") val height: Int?,
    @SerializedName("fps") val fps: Double?,
    @SerializedName("link") val link: String?
)

data class VideoPictureDto(
    @SerializedName("id") val id: Int,
    @SerializedName("nr") val nr: Int,
    @SerializedName("picture") val picture: String?
)

data class UserDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val name: String?,
    @SerializedName("url") val url: String?
)