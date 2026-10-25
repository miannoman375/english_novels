package com.novels.book.stories.View_mode

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.novels.book.stories.models.NovelDetails
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

class ReaderViewModel(val repo: DownloadRepository, val context: Context) : ViewModel() {

    private val client = OkHttpClient()
    val chapterText = MutableLiveData<String>()
    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String?>()

    suspend fun loadChapter(data: NovelDetails, position: Int) {
        isLoading.postValue(true)
        errorMessage.postValue(null)

        val episode = data.episodes.getOrNull(position)
        if (episode == null) {
            errorMessage.postValue("Chapter not found.")
            isLoading.postValue(false)
            return
        }

        val fileName = "${data.title}_${episode.title}.txt"

        val filePath = withContext(Dispatchers.IO) {
            val internal = context.filesDir
            val file = File(internal, fileName)

            if (file.exists()) {
                file.absolutePath
            } else {
                downloadChapter(episode.file_url, fileName)
            }
        }

        if (filePath != null) {
            val text = readFile(filePath)
            chapterText.postValue(text)
            saveDownloaded(data, filePath, position)
            withContext(Dispatchers.IO) {
                try {
                    repo.markChapterRead(episode.id, data.id)
                } catch (e: Exception) {
                    // Ignore db errors
                }
            }
        } else {
            errorMessage.postValue("Failed to load chapter. Please check your internet connection.")
        }

        isLoading.postValue(false)
    }


    private suspend fun downloadChapter(url: String, name: String): String? =
        withContext(Dispatchers.IO) {
            return@withContext try {
                val request = Request.Builder().url(url).build()
                val response = client.newCall(request).execute()

                if (!response.isSuccessful) return@withContext null

                val bytes = response.body?.bytes() ?: return@withContext null

                val file = File(context.filesDir, name)
                FileOutputStream(file).use { it.write(bytes) }
                file.absolutePath

            } catch (e: Exception) {
                null
            }
        }

    private suspend fun readFile(path: String): String =
        withContext(Dispatchers.IO) { File(path).readText() }



    private fun saveDownloaded(data: NovelDetails, path: String, pos: Int) {
        viewModelScope.launch {
            val ep = data.episodes[pos]

            if (!repo.isDownload(data.id)) {
                repo.addDownload(
                    download_novel(
                        novId = data.id, title = data.title, author = data.author, views = data.views, rate = data.rate, category_name = data.category_name,
                        cover_image = data.cover_image,
                    )
                )
            }

            repo.addChapDownload(
                download_chapter(chapterId =ep.id, novId = data.id, chapterTitle = ep.title, filePath = path)
            )
        }
    }
    
}