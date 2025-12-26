package com.novels.book.stories.models

import java.io.Serializable

data class NovelDetails(
    val id: Int,
    val title: String,
    val author: String,
    val views: Int,
    val rate: Double,
    val category_name: String,
    val cover_image: String,
    val status: String,
    val summary: String,
    val about: String,
    val episodes: List<ChapDetails>
): Serializable
