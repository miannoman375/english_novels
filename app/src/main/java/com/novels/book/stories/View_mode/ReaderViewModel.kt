package com.novels.book.stories.View_mode

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.novels.book.stories.models.NovelDetails
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.utils.ChapterFileStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.File
import java.io.IOException
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class ReaderViewModel(val repo: DownloadRepository, context: Context) : ViewModel() {
    private val files = ChapterFileStore(context.applicationContext.filesDir)
    private val client = OkHttpClient()
    private var requestId = 0
    private var activeCall: Call? = null
    val chapterText = MutableLiveData<String>()
    val isLoading = MutableLiveData<Boolean>()
    val errorMessage = MutableLiveData<String?>()

    // Called on the main thread by the reader's lifecycle coroutine.
    suspend fun loadChapter(data: NovelDetails, position: Int) {
        val currentRequest = ++requestId
        activeCall?.cancel()
        chapterText.value = ""
        errorMessage.value = null
        isLoading.value = true
        try {
            val episode = data.episodes.getOrNull(position)
                ?: throw IOException("Chapter not found.")
            val cached = withContext(Dispatchers.IO) {
                val record = repo.getDownloadedChapter(data.id, episode.id)
                files.existing(data.id, episode.id, record?.filePath)
            }
            val file = cached ?: downloadChapter(data.id, episode.id, episode.file_url)
            val text = withContext(Dispatchers.IO) {
                val content = file.readText()
                if (content.isBlank()) {
                    file.delete()
                    throw IOException("Chapter file is empty.")
                }
                content
            }
            if (currentRequest != requestId) return
            withContext(Dispatchers.IO) {
                ensureActive()
                if (!repo.isDownload(data.id)) {
                    repo.addDownload(download_novel(
                        novId = data.id, title = data.title, author = data.author,
                        views = data.views, rate = data.rate, category_name = data.category_name,
                        cover_image = data.cover_image
                    ))
                }
                repo.addChapDownload(download_chapter(
                    chapterId = episode.id, novId = data.id,
                    chapterTitle = episode.title, filePath = file.absolutePath
                ))
                repo.markChapterRead(episode.id, data.id)
            }
            if (currentRequest == requestId) chapterText.value = text
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (error: Exception) {
            if (currentRequest == requestId) {
                errorMessage.value = "Unable to load this chapter. Check your connection or storage and try again."
            }
        } finally {
            if (currentRequest == requestId) {
                activeCall = null
                isLoading.value = false
            }
        }
    }

    private suspend fun downloadChapter(novelId: Int, chapterId: Int, url: String): File =
        suspendCancellableCoroutine { continuation ->
            val call = client.newCall(Request.Builder().url(url).build())
            activeCall = call
            continuation.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, error: IOException) {
                    if (continuation.isActive) continuation.resumeWithException(error)
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        val file = response.use {
                            if (!it.isSuccessful) throw IOException("Chapter request failed")
                            val body = it.body ?: throw IOException("Empty chapter response")
                            files.write(novelId, chapterId, body.byteStream(), body.contentLength()) {
                                !continuation.isActive
                            }
                        }
                        if (continuation.isActive) continuation.resume(file)
                    } catch (error: Exception) {
                        if (continuation.isActive) continuation.resumeWithException(error)
                    }
                }
            })
        }

    override fun onCleared() {
        activeCall?.cancel()
        super.onCleared()
    }
}
