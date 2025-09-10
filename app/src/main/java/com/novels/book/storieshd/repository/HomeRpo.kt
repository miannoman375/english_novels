package com.novels.book.storieshd.repository

import androidx.lifecycle.MutableLiveData
import com.google.gson.Gson
import com.novels.book.storieshd.Apis.ApiService
import com.novels.book.storieshd.models.app_data_model
import com.novels.book.storieshd.models.home_model_catag
import com.novels.book.storieshd.response_class.response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.Dispatcher

class HomeRpo(private val apiService: ApiService) {

    private val home_content = MutableLiveData<response<List<home_model_catag>>>()
    val home_livedata get() = home_content

    fun loadhome() {
        home_livedata.postValue(response.loading_clas())

        CoroutineScope(Dispatchers.IO).launch {
            try {
//             val apiresponse=apiService.gethomeData()
//             val gson= Gson()

                val apiData = apiService.gethomeData()
//                val apiData = gson.fromJson(apiresponse.toString(), home_model_catag::class.java)
                home_livedata.postValue(response.success(apiData))
            } catch (e: Exception) {
                home_livedata.postValue(response.error_class(e.message ?: "Unknown Error"))
            }
        }
    }
}