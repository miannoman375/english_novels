package com.novels.book.stories.repository

import com.novels.book.stories.room_db.dao.download_dao
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.room_db.entity.read_chapter

class DownloadRepository(private val down_dao: download_dao) {
    suspend fun addDownload(novel: download_novel) {
        down_dao.add_download(novel)
    }

    suspend fun isDownload(nov_id: Int): Boolean {
        return down_dao.check_download(nov_id) != null
    }


    suspend fun getAllDownload(): List<download_novel> {
        return down_dao.get_all_download()
    }


    suspend fun addChapDownload(chap: download_chapter) {
        down_dao.add_chap_down(chap)
    }

    suspend fun getChapsDownload(id: Int): List<download_chapter> {
        return down_dao.get_all_chaps(id)
    }

    suspend fun getDownloadedChapter(novelId: Int, chapterId: Int): download_chapter? =
        down_dao.get_downloaded_chapter(novelId, chapterId)

    suspend fun markChapterRead(chapterId: Int, novId: Int) {
        down_dao.add_chap_read(read_chapter(chapterId = chapterId, novId = novId))
    }

    suspend fun isChapterRead(chapterId: Int): Boolean {
        return down_dao.cehck_read(chapterId) != null
    }

    suspend fun getReadChapters(novId: Int): List<read_chapter> {
        return down_dao.get_read_chaps(novId)
    }

}