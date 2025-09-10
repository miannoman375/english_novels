package com.novels.book.storieshd.View_mode

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.novels.book.storieshd.repository.HomeRpo

class home_view_model (private val repo : HomeRpo) : ViewModel(){
    val home_content get() = repo.home_livedata

    fun load_home()
    {
        repo.loadhome()
    }
}