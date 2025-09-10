package com.novels.book.storieshd.models

import java.io.Serializable

data class novel_detail_model (
    val bname:String?=null,
    val aname:String?=null,
    val imglink:String?=null,
    val summary:String?=null,
    val chapters: ArrayList<chapters_model>?=null,
): Serializable
