package com.novels.book.stories.room_db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.novels.book.stories.room_db.dao.download_dao
import com.novels.book.stories.room_db.dao.fav_dao
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.room_db.entity.fav_novel
import com.novels.book.stories.room_db.entity.read_chapter

@Database(entities = [fav_novel::class, download_novel::class, download_chapter::class, read_chapter::class], version = 1, exportSchema = false)
abstract class App_Db : RoomDatabase() {

    abstract fun fav_nov_dao(): fav_dao
    abstract fun down_nov_dao(): download_dao

    companion object {
        @Volatile
        private var INSTANCE: App_Db? = null

        fun getDB(context: Context): App_Db {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    App_Db::class.java,
                    "meme_videos_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}