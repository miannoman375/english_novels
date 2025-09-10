package com.novels.book.storieshd.models

data class Novel(
    val id: Int,
    val title: String,
    val auther: String,
    val summary: String,
    val image: String,
    val category_name: String,
    val episodes: List<Episode>
)
