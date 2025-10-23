package com.novels.book.stories.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.library_view_model
import com.novels.book.stories.repository.LibraryRepo

class library_view_model_fac(private val repo: LibraryRepo) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return library_view_model(repo) as T
    }
}