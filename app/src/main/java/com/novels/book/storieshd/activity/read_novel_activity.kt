package com.novels.book.storieshd.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.novels.book.storieshd.databinding.ActivityReadNovelBinding

class read_novel_activity : AppCompatActivity() {
    lateinit var binding: ActivityReadNovelBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding= ActivityReadNovelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.customToolbar.backBtn.setOnClickListener { finish() }

        val chap_name = intent.getStringExtra("chap")
        val novel_text = intent.getStringExtra("text")

        binding.chapterNameTxt.text=chap_name.toString()
        binding.chapterContentTxt.text=novel_text.toString()
    }
}