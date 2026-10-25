package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.DownloadedChapsScreen
import com.novels.book.stories.databinding.ItemDownloadNovelLayoutBinding
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.utils.Admobutils

class DownloadNovelsAdapter(val items: List<download_novel>, val activity: Activity) :
    RecyclerView.Adapter<DownloadNovelsAdapter.AdapViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdapViewHolder {
        return AdapViewHolder(
            binding = ItemDownloadNovelLayoutBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: AdapViewHolder,
        position: Int
    ) {
        val model = items[position]
        holder.bin_fun(model, activity)
    }

    override fun getItemCount() = items.size

    class AdapViewHolder(val binding: ItemDownloadNovelLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bin_fun(model: download_novel, activity: Activity) {
            Glide.with(activity).load(model.cover_image)
                .placeholder(R.drawable.ic_placeholder_port)
                .error(R.drawable.ic_placeholder_port)
                .into(binding.ivNovelCover)
            binding.tvNovelName.text = model.title
            binding.tvNovelAuthor.text = model.author
            binding.tvCategName.text=model.category_name
            binding.tvStatusText.text="${model.views}K"

            binding.ReadButton .setOnClickListener {
                Admobutils.handleClick(activity, activity.getString(R.string.INTERSID))
                {
                    val intent = Intent(activity, DownloadedChapsScreen::class.java)
                    intent.putExtra("id", model.novId)
                    intent.putExtra("name", model.title)
                    activity.startActivity(intent)
                }
            }
        }
    }
}