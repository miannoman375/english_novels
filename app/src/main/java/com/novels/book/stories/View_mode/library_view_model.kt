package com.novels.book.stories.View_mode

import androidx.lifecycle.ViewModel
import com.novels.book.stories.models.Episode
import com.novels.book.stories.models.Novel
import com.novels.book.stories.repository.LibraryRepo

class library_view_model(private val repo : LibraryRepo) : ViewModel() {

    val library_content get() = repo.library_livedata

    fun get_library_data()
    {
        repo.get_library()
    }


    fun getNovelById(id: Int): Novel? {
        return library_content.value?.data?.results?.find { it.id == id }
    }

    fun getEpisodeById(novelId: Int, episodeId: Int): Episode? {
        return getNovelById(novelId)?.episodes?.find { it.id == episodeId }
    }
}