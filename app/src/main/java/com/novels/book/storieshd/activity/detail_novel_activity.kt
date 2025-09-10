package com.novels.book.storieshd.activity

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.novels.book.storieshd.databinding.ActivityDetailNovelBinding
import com.novels.book.storieshd.models.novel_detail_model

class detail_novel_activity : AppCompatActivity() {

    lateinit var binding: ActivityDetailNovelBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailNovelBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.customToolbar.backBtn.setOnClickListener { finish() }

        val novel = intent.getSerializableExtra("novel") as novel_detail_model


        novel?.let {
            binding.customToolbar.toolbarText.text=it.bname
            Glide.with(this).load(it.imglink.toString())
                .into(binding.novelImage)
            binding.nameText.text=it.bname.toString()
            binding.autherText.text=it.aname.toString()
            binding.summaryText.text=it.summary.toString()
        }

        binding.readButton.setOnClickListener {
            val intent = Intent(this@detail_novel_activity, chapters_list_activity::class.java)
            intent.putExtra("novel",novel )
            startActivity(intent)
        }
    }
}