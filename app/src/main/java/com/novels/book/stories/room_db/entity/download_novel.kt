package com.novels.book.stories.room_db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity (tableName = "download_novel")
data class download_novel(
    @PrimaryKey
    val novId: Int,
    val title: String,
    val author: String,
    val views: Int,
    val rate: Double,
    val category_name: String,
    val cover_image: String
)
