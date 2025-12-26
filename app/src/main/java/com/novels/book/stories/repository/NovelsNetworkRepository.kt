package com.novels.book.stories.repository

import com.novels.book.stories.Apis.ApiService
import com.novels.book.stories.models.CategoriesModel
import com.novels.book.stories.models.HomeCategory
import com.novels.book.stories.models.NovelDetails
import com.novels.book.stories.models.NovelsList
import com.novels.book.stories.response_class.Response
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NovelsNetworkRepository(private val apiService: ApiService) {

    suspend fun loadCategories(apikey:String): List<CategoriesModel>{
        return apiService.getCategories(apikey)
    }

    suspend fun loadNovelsList(apikey: String,id: Int) : List<NovelsList>{
        return apiService.getCategoryNovels(apikey,id)
    }

    suspend fun loadNovelDetails(apikey: String,id: Int): NovelDetails {
        return apiService.getNovelDetail(apikey,id)
    }

   suspend fun loadHomeCategs(apikey: String): List<HomeCategory> {
       return apiService.getHomeCategories(apikey)
    }


    suspend fun searchNovels(apikey: String,query: String): List<NovelsList>{
        return apiService.searchNovels(apikey,query)
    }

}