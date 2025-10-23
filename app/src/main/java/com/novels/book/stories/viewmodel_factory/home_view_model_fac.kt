package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.home_view_model
import com.novels.book.stories.repository.HomeRpo

class home_view_model_fac (private val repo: HomeRpo) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return home_view_model(repo) as T
    }
}