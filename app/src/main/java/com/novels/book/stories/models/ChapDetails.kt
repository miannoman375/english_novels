package com.novels.book.stories.models

import java.io.Serializable

data class ChapDetails(
    val id: Int,
    val title: String,
    val file_url: String
): Serializable
