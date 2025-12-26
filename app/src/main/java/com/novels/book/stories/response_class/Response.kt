package com.novels.book.stories.response_class

sealed class Response<T> {
    data class Loading<T>(val loading:T?=null) : Response<T>()
    data class Success<T>(val data: T) : Response<T>()
    data class Error<T>(val throwable: Throwable) : Response<T>()
}