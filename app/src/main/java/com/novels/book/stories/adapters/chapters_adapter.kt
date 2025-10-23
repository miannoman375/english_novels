package com.novels.book.stories.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.databinding.ItemChaptersListBinding
import com.novels.book.stories.models.Episode

class chapters_adapter(val list: ArrayList<Episode>, val activity: Activity, val episode_click: (Episode) -> Unit) :
    RecyclerView.Adapter<chapters_adapter.myview>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemChaptersListBinding.inflate(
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


    inner class myview(val binding: ItemChaptersListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: Episode, activity: Activity) {
            binding.tvChapName.text = model.name
            binding.chapButton.setOnClickListener {
                episode_click(model)
            }
//            binding.chapButton.setOnClickListener {
//                val intent = Intent(activity, read_novel_activity::class.java)
//                intent.putExtra("chap", model.text)
//                activity.startActivity(intent)
//            }

        }
    }
}