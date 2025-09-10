package com.novels.book.storieshd.View_mode

import androidx.lifecycle.ViewModel
import com.novels.book.storieshd.repository.app_repo
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class App_view_model(private val repo : app_repo) : ViewModel() {
    val appLiveData get() =repo.app_content_ld


    fun loadAppdata() {
        CoroutineScope(Dispatchers.IO).launch {
            repo.load_all_app()
        }
    }
}