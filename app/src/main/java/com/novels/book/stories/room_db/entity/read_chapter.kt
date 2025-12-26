package com.novels.book.stories.room_db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "read_chapter")
data class read_chapter(
    @PrimaryKey
    val chapterId: Int,
    val novId: Int,
)
