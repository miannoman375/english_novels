package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.R
import com.novels.book.stories.activity.ReadDownNovelScreen
import com.novels.book.stories.databinding.ItemEpisodeLayoutBinding
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.utils.Admobutils

class DownChapsListAdapter(val items : ArrayList<download_chapter>, val Novelname: String, val activity: Activity): RecyclerView.Adapter<DownChapsListAdapter.onboarding_view_holder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): onboarding_view_holder {
        return onboarding_view_holder(binding = ItemEpisodeLayoutBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun onBindViewHolder(
        holder: onboarding_view_holder,
        position: Int
    ) {
        val model=items[position]
        holder.bin_fun(model,Novelname,activity)
    }

    override fun getItemCount()=items.size

    class onboarding_view_holder(val binding: ItemEpisodeLayoutBinding): RecyclerView.ViewHolder(binding.root)
    {
        fun bin_fun(model: download_chapter,Novelname: String, activity: Activity){
            binding.tvChapName.text=model.chapterTitle
            binding.root.setOnClickListener {
                Admobutils.handleClick(activity, activity.getString(R.string.INTERSID))
                {
                    val intent = Intent(activity, ReadDownNovelScreen::class.java)
                    intent.putExtra("path", model.filePath)
                    intent.putExtra("name", Novelname)
                    activity.startActivity(intent)
                }
            }
        }
    }
}