package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.CategoriesViewModel
import com.novels.book.stories.View_mode.NovelsListViewModel
import com.novels.book.stories.repository.NovelsNetworkRepository

class NovelsListViewModelFac (private val repo: NovelsNetworkRepository) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NovelsListViewModel(repo) as T
    }
}