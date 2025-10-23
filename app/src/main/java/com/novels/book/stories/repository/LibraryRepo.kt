package com.novels.book.stories.repository

import androidx.lifecycle.MutableLiveData
import com.novels.book.stories.Apis.ApiService
import com.novels.book.stories.models.library_model_api
import com.novels.book.stories.response_class.response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class LibraryRepo(private val api_service: ApiService) {
    private val library_content = MutableLiveData<response<library_model_api>>()

    val library_livedata get() = library_content

    fun get_library() {
        library_livedata.postValue(response.loading_clas())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val library_data = api_service.getlibraryData()
                library_livedata.postValue(response.success(library_data))
            } catch (e: Exception) {
                library_livedata.postValue(response.error_class(e.message.toString()))
            }
        }
    }
}