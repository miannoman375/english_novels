package com.novels.book.stories.room_db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.novels.book.stories.room_db.entity.fav_novel

@Dao
interface fav_dao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun ad_fav(novel: fav_novel)

    @Delete
    suspend fun del_fav(nove: fav_novel)

    @Query(value = "SELECT * FROM fav_novel")
    suspend fun get_all_fav(): List<fav_novel>


    @Query(value = "SELECT * FROM fav_novel WHERE novId = :nid")
    suspend fun check_fav(nid: Int): fav_novel?
}