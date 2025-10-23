package com.novels.book.stories.View_mode

import androidx.lifecycle.ViewModel
import com.novels.book.stories.models.home_model_ai
import com.novels.book.stories.repository.HomeRpo
import com.novels.book.stories.response_class.response

class home_view_model(private val repo: HomeRpo) : ViewModel() {
    val home_content get() = repo.home_livedata

    fun load_home() {
        repo.loadhome()
    }

    fun getNovelById(novelId: Int): home_model_ai? {
        val data = (home_content.value as? response.success<List<home_model_ai>>)?.data
        return data?.find { category ->
            category.novels.any { it.id == novelId }
        }
    }

    fun getEpisodeById(novelId: Int, episodeId: Int) =
        getNovelById(novelId)?.novels?.find { it.id == novelId }?.episodes?.find { it.id == episodeId }
}