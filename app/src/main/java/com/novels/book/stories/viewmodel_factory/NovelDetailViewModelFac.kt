package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.NovelDetailViewModel
import com.novels.book.stories.repository.NovelsNetworkRepository

class NovelDetailViewModelFac (private val repo: NovelsNetworkRepository) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return NovelDetailViewModel(repo) as T
    }
}