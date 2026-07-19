package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadEntity(
    @PrimaryKey val id: String,
    val title: String,
    val type: String, // MOVIE, SHOW, LIVESTREAM
    val posterUrl: String,
    val videoUrl: String,
    val description: String,
    val language: String,
    val languageCode: String,
    val duration: String,
    val year: String,
    val genre: String,
    val primaryColorHex: String,
    val secondaryColorHex: String,
    val fileSize: String,
    val localFilePath: String,
    val downloadTimestamp: Long = System.currentTimeMillis(),
    val cachedCaptionsJson: String = "" // Serialized List<CaptionLine> in translated language
)
