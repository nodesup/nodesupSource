package com.museum.xrguide.data

import androidx.annotation.RawRes

data class Exhibit(
    val id: String,
    val title: String,
    val subtitle: String,
    val location: String,
    val tags: List<String>,
    val summary: String,
    val facts: List<String>,
    val keywords: Set<String>,
    @RawRes val audioRes: Int?,
    val narrationScript: String
)

data class RecognitionLabel(
    val value: String,
    val confidence: Float,
    val timestamp: Long = System.currentTimeMillis()
)
