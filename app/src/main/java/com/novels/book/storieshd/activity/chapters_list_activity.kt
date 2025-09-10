package com.novels.book.storieshd.activity

import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.novels.book.storieshd.adapters.chapters_adapter
import com.novels.book.storieshd.databinding.ActivityChaptersListBinding
import com.novels.book.storieshd.models.chapters_model
import com.novels.book.storieshd.models.novel_detail_model

class chapters_list_activity : AppCompatActivity() {

    lateinit var binding: ActivityChaptersListBinding

    val chap_list: ArrayList<chapters_model> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChaptersListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.customToolbar.backBtn.setOnClickListener { finish() }

        val novel = intent.getSerializableExtra("novel") as novel_detail_model


        novel?.let {
            binding.customToolbar.toolbarText.text=it.bname
            Log.d("NovelData", "Book Name: ${it.bname}, Author: ${it.aname}, Img: ${it.imglink}, Chapters: ${it.chapters}")
            chap_list.clear()
            val templist=it.chapters
            templist?.forEach {
                chap_list.add(it)
            }

            val adapter= chapters_adapter(chap_list,this@chapters_list_activity)
            binding.chapterRcv.adapter=adapter
        }
    }
}