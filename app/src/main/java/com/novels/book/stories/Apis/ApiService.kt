package com.novels.book.stories.Apis

import com.novels.book.stories.models.home_model_ai
import com.novels.book.stories.models.library_model_api
import retrofit2.http.GET

interface ApiService {

    @GET("api/home/")
    suspend fun gethomeData() : List<home_model_ai>


    @GET("api/library/")
    suspend fun getlibraryData() : library_model_api
}