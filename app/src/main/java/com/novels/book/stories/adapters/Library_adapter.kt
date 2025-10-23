package com.novels.book.stories.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.databinding.ItemLibraryNovelBinding
import com.novels.book.stories.models.Novel

class Library_adapter(val list: ArrayList<Novel>, val activity: Activity, private val onclick_listner :(Novel) -> Unit) :
    RecyclerView.Adapter<Library_adapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemLibraryNovelBinding.inflate(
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
        val model=list[position]
        holder.bind(model,activity)
    }

    override fun getItemCount()=list.size

   inner class myview(val binding: ItemLibraryNovelBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: Novel, activity: Activity)
        {
            binding.nameText.text=model.title.toString()
            binding.autherText.text = model.auther.toString()
            Glide.with(activity).load(model.image)
                .into(binding.novelImage)
            binding.root.setOnClickListener {
//                val intent = Intent(activity, detail_novel_activity::class.java)
//                intent.putExtra("novel", model)
//                activity.startActivity(intent)

                onclick_listner(model)

            }
        }
    }
}