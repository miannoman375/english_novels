package com.novels.book.storieshd.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.storieshd.activity.detail_novel_activity
import com.novels.book.storieshd.databinding.ItemNovelImgBinding
import com.novels.book.storieshd.databinding.ItemNovelLinerBinding
import com.novels.book.storieshd.models.novel_detail_model

class home_child_adapter(val list: ArrayList<novel_detail_model>, val activity: Activity) :
    RecyclerView.Adapter<home_child_adapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemNovelLinerBinding.inflate(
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

    class myview(val binding: ItemNovelLinerBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: novel_detail_model, activity: Activity) {
            binding.autherName.text=model.aname.toString()
            binding.novelName.text = model.bname.toString()
            Glide.with(activity).load(model.imglink)
                .into(binding.novelImg)

            binding.root.setOnClickListener {
                val intent = Intent(activity, detail_novel_activity::class.java)
                intent.putExtra("novel", model)
                activity.startActivity(intent)
            }
        }
    }
}