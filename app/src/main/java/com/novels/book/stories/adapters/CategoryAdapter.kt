package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelsLlistScreen
import com.novels.book.stories.databinding.ItemCategoryLayoutBinding
import com.novels.book.stories.models.CategoriesModel
import com.novels.book.stories.utils.Admobutils

class CategoryAdapter(val items: List<CategoriesModel>, val activity: Activity) :
    RecyclerView.Adapter<CategoryAdapter.AdaptViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdaptViewHolder {
        return AdaptViewHolder(
            binding = ItemCategoryLayoutBinding.inflate(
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

    class AdaptViewHolder(val binding: ItemCategoryLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bin_fun(model: CategoriesModel, activity: Activity) {
            Glide.with(activity).load(model.image)
                .placeholder(R.drawable.ic_placeholder_sqr)
                .error(R.drawable.ic_placeholder_sqr)
                .into(binding.ivCategGraphic)
            binding.tvCategName.text = model.name


            binding.root.setOnClickListener {
                Admobutils.handleClick(activity, activity.getString(R.string.INTERSID))
                {
                    val intent = Intent(activity, NovelsLlistScreen::class.java)
                    intent.putExtra("id", model.id)
                    intent.putExtra("name", model.name)
                    activity.startActivity(intent)
                }
            }
        }
    }
}