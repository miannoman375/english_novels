package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.activity.NovelsLlistScreen
import com.novels.book.stories.databinding.ItemHomeCategLayoutBinding
import com.novels.book.stories.models.HomeCategory
import com.novels.book.stories.models.NovelsList

class HomeCategsAdapter(val items: List<HomeCategory>, val activity: Activity) :
    RecyclerView.Adapter<HomeCategsAdapter.AdapterViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdapterViewHolder {
        return AdapterViewHolder(
            binding = ItemHomeCategLayoutBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun onBindViewHolder(
        holder: AdapterViewHolder,
        position: Int
    ) {
        val model = items[position]
        holder.bin_fun(model, activity)
    }

    override fun getItemCount() = items.size

    class AdapterViewHolder(val binding: ItemHomeCategLayoutBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bin_fun(model: HomeCategory, activity: Activity) {
            binding.tvCategName.text=model.name
            binding.RcvNovel.Set_up_Child_rcv(model.novels,activity)
            binding.tvAllButton.setOnClickListener {
                val intent = Intent(activity, NovelsLlistScreen::class.java)
                intent.putExtra("id", model.id)
                intent.putExtra("name", model.name)
                activity.startActivity(intent)
            }

        }
        private fun RecyclerView.Set_up_Child_rcv(novelsList: List<NovelsList>, activity: Activity)
        {
            val adapter= HomeChildAdapter(list = novelsList,activity)
            this.adapter=adapter
        }
    }
}