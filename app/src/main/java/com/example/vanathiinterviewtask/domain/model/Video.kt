package com.example.vanathiinterviewtask.domain.model

/**
 * Core domain entity representing a single video in the feed.
 * This is what the UI layer works with — completely decoupled from API DTOs.
 */
data class Video(
    val id: Int,
    val width: Int,
    val height: Int,
    val duration: Int,
    val thumbnailUrl: String,
    val videoUrl: String,
    val authorName: String,
    val pexelsUrl: String
)

/**
 * Wraps a page of videos along with pagination metadata.
 */
data class VideoPage(
    val videos: List<Video>,
    val currentPage: Int,
    val totalResults: Int,
    val hasNextPage: Boolean
)

/**
 * Generic sealed result type used across all layers instead of throwing exceptions.
 */
sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}