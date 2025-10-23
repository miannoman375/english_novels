package com.novels.book.stories.repository

import androidx.lifecycle.MutableLiveData
import com.novels.book.stories.Apis.ApiService
import com.novels.book.stories.models.home_model_ai
import com.novels.book.stories.response_class.response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class HomeRpo(private val apiService: ApiService) {

    private val home_content = MutableLiveData<response<List<home_model_ai>>>()
    val home_livedata get() = home_content

    fun loadhome() {
        home_livedata.postValue(response.loading_clas())

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val apiData = apiService.gethomeData()
                home_livedata.postValue(response.success(apiData))
            } catch (e: Exception) {
                home_livedata.postValue(response.error_class(e.message ?: "Unknown Error"))
            }
        }
    }
}