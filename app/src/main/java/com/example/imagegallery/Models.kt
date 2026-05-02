package com.example.imagegallery

import androidx.room.Entity
import androidx.room.PrimaryKey

data class UnsplashResponse(
    val results: List<ImageItem>,
    val total: Int
)

data class ImageItem(
    val id: String,
    val urls: UnsplashUrls,
    val alt_description: String?
)

data class UnsplashUrls(
    val small: String,
    val thumb: String
)

data class ProcessedImage(val imageItem: ImageItem, val aiTags: List<String>)

@Entity(tableName = "analysis_results")
data class AnalysisResult(
    @PrimaryKey val id: String,
    val tags: List<String>
)
