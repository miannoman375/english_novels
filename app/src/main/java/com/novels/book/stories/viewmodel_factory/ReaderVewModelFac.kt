package com.novels.book.stories.viewmodel_factory

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.ReaderViewModel
import com.novels.book.stories.repository.DownloadRepository

class ReaderVewModelFac(
    private val repo: DownloadRepository,
    private val ctx: Context
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ReaderViewModel(repo, ctx.applicationContext) as T
    }
}