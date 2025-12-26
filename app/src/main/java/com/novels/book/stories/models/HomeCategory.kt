package com.novels.book.stories.models

data class HomeCategory(
    val id: Int,
    val name: String,
    val image: String?,
    val novels: List<NovelsList>
)