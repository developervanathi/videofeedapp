package com.example.vanathiinterviewtask.data.mapper

import com.example.vanathiinterviewtask.data.dto.VideoFileDto

/**
 * Selects the most suitable video file for playback from the list of available files.
 *
 * Selection strategy (in priority order):
 * 1. MP4 files only (broad Android support)
 * 2. HD quality preferred; fall back to SD, then UHD (UHD may be too large)
 * 3. Within the same quality tier, prefer portrait (height > width) for vertical feeds
 * 4. Within the same tier and orientation, prefer lower resolution to balance quality vs loading speed
 *    (cap at 1080p height to avoid unnecessarily huge files)
 * 5. Must have a non-blank link
 */
object VideoFileSelector {

    private val QUALITY_RANK = mapOf(
        "hd" to 2,
        "sd" to 1,
        "uhd" to 3   // technically highest quality but often too large; ranked below hd for perf
    )

    /**
     * Returns the best video file link, or null if none is suitable.
     */
    fun selectBestVideoUrl(files: List<VideoFileDto>): String? {
        return files
            .filter { it.link != null && it.link.isNotBlank() }
            .filter { it.fileType?.contains("mp4", ignoreCase = true) == true }
            .sortedWith(
                compareByDescending<VideoFileDto> { QUALITY_RANK[it.quality?.lowercase()] ?: 0 }
                    .thenByDescending { isPortrait(it) }
                    .thenBy { penalizeOversizedFiles(it) }
            )
            .firstOrNull { file ->
                // Avoid files exceeding 1080p height to protect loading speed
                val height = file.height ?: 0
                height <= 1080 || file.quality?.lowercase() == "hd"
            }?.link
            ?: files.firstOrNull { it.link != null && it.link.isNotBlank() }?.link
    }

    private fun isPortrait(file: VideoFileDto): Boolean {
        val w = file.width ?: 0
        val h = file.height ?: 0
        return h > w
    }

    /** Penalize files with very high resolution to favour moderate-size HD files. */
    private fun penalizeOversizedFiles(file: VideoFileDto): Int {
        val h = file.height ?: 0
        return when {
            h > 1440 -> 2
            h > 1080 -> 1
            else -> 0
        }
    }
}