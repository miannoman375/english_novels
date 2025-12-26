package com.novels.book.stories.View_mode

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novels.book.stories.repository.FavRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.entity.fav_novel
import kotlinx.coroutines.launch

class FavViewModel(private val repo: FavRepository) : ViewModel() {
    private val favnovel = MutableLiveData<Response<List<fav_novel>>>()
    val favNovelLD get() = favnovel

    fun LoadFavNovels() {
        favnovel.value= Response.Loading()
        viewModelScope.launch {
            try {
                val novels=repo.getfavs()
                favnovel.value= Response.Success(novels)
            }catch (e: Exception){
                favnovel.value= Response.Error(e)
            }
        }
    }

    suspend fun adNovelfav(novel: fav_novel) {
        repo.addfav(novel)
    }

    suspend fun delFeavNovel(novel: fav_novel) {
        repo.delfav(novel)
    }

    suspend fun checkFavNovel(id: Int) : Boolean {
        return repo.isfav(id)
    }

}