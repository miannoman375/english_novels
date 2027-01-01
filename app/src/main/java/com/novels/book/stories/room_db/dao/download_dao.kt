package com.novels.book.stories.room_db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.room_db.entity.read_chapter

@Dao
interface download_dao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add_download(novel: download_novel)

    @Query("SELECT * FROM download_novel")
    suspend fun get_all_download(): List<download_novel>

    @Query(value = "SELECT * FROM download_novel WHERE novId = :nid")
    suspend fun check_download(nid: Int): download_novel?


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add_chap_down(chapter: download_chapter)

    @Query("SELECT * FROM downloaded_chapters WHERE novId = :novId")
    suspend fun get_all_chaps(novId: Int): List<download_chapter>


    @Query("SELECT * FROM downloaded_chapters WHERE novId = :novelId AND chapterId = :chapterId LIMIT 1")
    suspend fun get_downloaded_chapter(novelId: Int, chapterId: Int): download_chapter?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun add_chap_read(chapter: read_chapter)

    @Query("SELECT * FROM read_chapter WHERE novId = :novId")
    suspend fun get_read_chaps(novId: Int): List<read_chapter>

    @Query(value = "SELECT * FROM read_chapter WHERE chapterId = :nid")
    suspend fun cehck_read(nid: Int): read_chapter?



}