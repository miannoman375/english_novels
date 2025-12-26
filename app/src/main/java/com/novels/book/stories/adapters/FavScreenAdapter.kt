package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelDetailsScreen
import com.novels.book.stories.databinding.ItemFavNovelLayoutBinding
import com.novels.book.stories.room_db.entity.fav_novel
import com.novels.book.stories.utils.Admobutils

class FavScreenAdapter(val items: List<fav_novel>, val activity: Activity) :
    RecyclerView.Adapter<FavScreenAdapter.onboarding_view_holder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): onboarding_view_holder {
        return onboarding_view_holder(
            binding = ItemFavNovelLayoutBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: onboarding_view_holder,
        position: Int
    ) {
        val model = items[position]
        holder.bin_fun(model, activity)
    }

    override fun getItemCount() = items.size

    class onboarding_view_holder(val binding: ItemFavNovelLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bin_fun(model: fav_novel, activity: Activity) {
            Glide.with(activity).load(model.cover_image)
                .placeholder(R.drawable.ic_placeholder_port)
                .error(R.drawable.ic_placeholder_port)
                .into(binding.ivNovelCover)
            binding.tvNovelName.text = model.title
            binding.tvNovelAuthor.text = model.author
//            binding.tvGenre.text = model.category_name
//            binding.tvViews.text = "👁 ${model.views}K"
//            binding.tvRating.text = "★ ${model.rate}"

            binding.root.setOnClickListener {
                Admobutils.handleClick(activity, activity.getString(R.string.INTERSID))
                {
                    val intent = Intent(activity, NovelDetailsScreen::class.java)
                    intent.putExtra("id", model.novId)
                    activity.startActivity(intent)
                }
            }
        }
    }
}