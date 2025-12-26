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

}