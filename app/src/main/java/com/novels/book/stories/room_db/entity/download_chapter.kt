package com.novels.book.stories.room_db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloaded_chapters")
data class download_chapter(
    @PrimaryKey
    val chapterId: Int,
    val novId: Int,
    val chapterTitle: String,
    val filePath: String
)
