package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelDetailsScreen
import com.novels.book.stories.databinding.ItemNovelHomeLayoutBinding
import com.novels.book.stories.models.NovelsList

class HomeChildAdapter(val list: List<NovelsList>, val activity: Activity) :
    RecyclerView.Adapter<HomeChildAdapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemNovelHomeLayoutBinding.inflate(
                LayoutInflater.from(activity),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: myview,
        position: Int
    ) {
        val model = list[position]
        holder.bind(model, activity)
    }

    override fun getItemCount() = list.size

    class myview(val binding: ItemNovelHomeLayoutBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: NovelsList, activity: Activity) {
            binding.tvNovelTitle.text = model.title.toString()
            Glide.with(activity).load(model.cover_image).placeholder(R.drawable.ic_placeholder_port)
                .error(R.drawable.ic_placeholder_port)
                .into(binding.ivNovelCover)

            binding.root.setOnClickListener {
                val intent = Intent(activity, NovelDetailsScreen::class.java)
                intent.putExtra("name", model.title)
                intent.putExtra("id",model.id)
                activity.startActivity(intent)
            }
        }
    }
}