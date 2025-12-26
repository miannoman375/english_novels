package com.novels.book.stories.models

data class NovelsList(
    val id: Int,
    val title: String,
    val author: String,
    val views: Int,
    val rate: Double,
    val category_name: String,
    val status: String,
    val cover_image: String
)



