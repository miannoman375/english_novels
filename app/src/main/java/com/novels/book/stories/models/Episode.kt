package com.novels.book.stories.models

import java.io.Serializable

data class Episode(
    val id: Int,
    val name: String,
    val text: String
) : Serializable
