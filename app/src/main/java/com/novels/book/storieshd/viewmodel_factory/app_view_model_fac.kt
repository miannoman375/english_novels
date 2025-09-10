package com.novels.book.storieshd.viewmodel_factory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.storieshd.View_mode.App_view_model
import com.novels.book.storieshd.repository.app_repo

class app_view_model_fac(private val repo: app_repo) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return App_view_model(repo) as T
    }
}