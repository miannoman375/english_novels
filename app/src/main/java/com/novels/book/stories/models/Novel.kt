package com.novels.book.stories.models

import java.io.Serializable

data class Novel(
    val id: Int,
    val title: String,
    val auther: String,
    val summary: String,
    val image: String,
    val category_name: String,
    val episodes: List<Episode>
) : Serializable
