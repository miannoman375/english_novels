package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelDetailsScreen
import com.novels.book.stories.databinding.ItemNovelsListLayoutBinding
import com.novels.book.stories.models.NovelsList
import com.novels.book.stories.utils.Admobutils

class CategNovelListAdapter(val items: List<NovelsList>, val activity: Activity) :
    RecyclerView.Adapter<CategNovelListAdapter.AdaptViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdaptViewHolder {
        return AdaptViewHolder(
            binding = ItemNovelsListLayoutBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: AdaptViewHolder,
        position: Int
    ) {
        val model = items[position]
        holder.bin_fun(model, activity)
    }

    override fun getItemCount() = items.size

    class AdaptViewHolder(val binding: ItemNovelsListLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bin_fun(model: NovelsList, activity: Activity) {
            Glide.with(activity).load(model.cover_image)
                .placeholder(R.drawable.ic_placeholder_port)
                .error(R.drawable.ic_placeholder_port)
                .into(binding.ivNovelCover)
            binding.tvNovelName.text = model.title
            binding.tvNovelAuthor.text = model.author
            binding.tvStatusText.text=model.status
            binding.tvviews.text="${model.views} K"

            binding.root.setOnClickListener {
                Admobutils.handleClick(activity, activity.getString(R.string.INTERSID))
                {
                    val intent = Intent(activity, NovelDetailsScreen::class.java)
                    intent.putExtra("id", model.id)
                    activity.startActivity(intent)
                }
            }
        }
    }
}