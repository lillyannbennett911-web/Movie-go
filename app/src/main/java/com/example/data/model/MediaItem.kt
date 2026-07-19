package com.example.data.model

enum class MediaType {
    MOVIE, SHOW, LIVESTREAM
}

data class CaptionLine(
    val id: Int,
    val startMs: Long,
    val endMs: Long,
    val text: String
)

data class MediaItem(
    val id: String,
    val title: String,
    val type: MediaType,
    val posterUrl: String = "",
    val videoUrl: String = "",
    val description: String,
    val language: String,
    val languageCode: String,
    val duration: String,
    val year: String,
    val genre: String,
    val isLive: Boolean = false,
    val country: String = "Global",
    val originalCaptions: List<CaptionLine> = emptyList(),
    val primaryColorHex: String = "#FF1E1E1E",
    val secondaryColorHex: String = "#FF0D0D0D"
)
