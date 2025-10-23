package com.novels.book.stories.models

import java.io.Serializable

data class library_model_api(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<Novel>
) : Serializable
