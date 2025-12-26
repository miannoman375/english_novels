package com.novels.book.stories.repository

import com.novels.book.stories.room_db.dao.fav_dao
import com.novels.book.stories.room_db.entity.fav_novel

class FavRepository(private val favDao: fav_dao) {
    suspend fun addfav(novel: fav_novel) {
        favDao.ad_fav(novel)
    }

    suspend fun delfav(novel: fav_novel) {
        favDao.del_fav(novel)
    }

    suspend fun isfav(nov_id: Int): Boolean {
        return favDao.check_fav(nov_id) != null
    }
    suspend fun getfavs(): List<fav_novel>{
        return favDao.get_all_fav()
    }


}