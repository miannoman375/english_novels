package com.novels.book.stories.View_mode

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import kotlinx.coroutines.launch

class DownloadViewModell(private val repo: DownloadRepository) : ViewModel() {

    private val downloadData= MutableLiveData<Response<List<download_novel>>>()
    val downloadedLD get() = downloadData
    fun getAllDownloads() {
        downloadData.value= Response.Loading()
        viewModelScope.launch {
            try {
                val data=repo.getAllDownload()
                downloadData.value= Response.Success(data)
            }catch (e: Exception) {
                downloadData.value = Response.Error(e)
            }
        }
    }
    private val chapDownData= MutableLiveData<Response<List<download_chapter>>>()
    val chapDownLD get() = chapDownData
    fun getChapDown(id: Int) {
        chapDownData.value= Response.Loading()
        viewModelScope.launch {
            try {
                val data=repo.getChapsDownload(id)
                chapDownData.value= Response.Success(data)
            }catch (e: Exception) {
                chapDownData.value = Response.Error(e)
            }
        }

    }

    suspend fun adDowNovel(novel: download_novel) {
        repo.addDownload(novel)
    }

    suspend fun isDownload(id: Int) : Boolean {
        return repo.isDownload(id)
    }


    suspend fun addChapDown(chap_d: download_chapter)
    {
        repo.addChapDownload(chap_d)
    }

}