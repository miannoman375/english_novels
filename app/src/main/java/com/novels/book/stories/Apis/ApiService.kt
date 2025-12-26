package com.novels.book.stories.Apis

import com.novels.book.stories.models.CategoriesModel
import com.novels.book.stories.models.HomeCategory
import com.novels.book.stories.models.NovelsList
import com.novels.book.stories.models.NovelDetails
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface ApiService {

    @GET("novapi/home/")
    suspend fun getHomeCategories(
        @Header("Authorization") apikey: String
    ): List<HomeCategory>

    @GET("novapi/category/")
    suspend fun getCategories(
        @Header("Authorization") apikey: String
    ): List<CategoriesModel>



    @GET("novapi/category/search/")
    suspend fun getCategoryNovels(
        @Header("Authorization") apikey: String,
        @Query("id") id: Int
    ): List<NovelsList>

    @GET("novapi/novels/search/")
    suspend fun getNovelDetail(
        @Header("Authorization") apikey: String,
        @Query("id") id: Int
    ): NovelDetails


    @GET("novapi/novels/search_query/")
    suspend fun searchNovels(
        @Header("Authorization") apikey: String,
        @Query("q") quer: String
    ): List<NovelsList>
}