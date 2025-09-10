package com.novels.book.storieshd.Apis

import com.novels.book.storieshd.models.home_model_catag
import retrofit2.http.GET

interface ApiService {

    @GET("api/home/")
    suspend fun gethomeData() : List<home_model_catag>
}