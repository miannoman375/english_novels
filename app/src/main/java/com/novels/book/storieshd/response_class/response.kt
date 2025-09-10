package com.novels.book.storieshd.response_class

sealed class response<t> (
    val data :t?=null,
    val error :String?=null,
    val loading : Int=0
) {
    class loading_clas<t>(private val progress_m:Int=0) : response<t>(loading = progress_m)
    class success<t>(private val data_m:t?) : response<t>(data =data_m)
    class error_class<t>(private val error_m:String?) : response<t>(error=error_m)

}