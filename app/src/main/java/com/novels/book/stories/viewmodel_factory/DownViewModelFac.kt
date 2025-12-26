package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.DownloadViewModell
import com.novels.book.stories.repository.DownloadRepository

class DownViewModelFac (private val repo: DownloadRepository) : ViewModelProvider.Factory{

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return DownloadViewModell(repo) as T
    }
}