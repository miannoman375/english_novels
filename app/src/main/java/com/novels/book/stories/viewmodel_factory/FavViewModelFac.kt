package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.FavViewModel
import com.novels.book.stories.repository.FavRepository

class FavViewModelFac (private val repo: FavRepository) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return FavViewModel(repo) as T
    }
}