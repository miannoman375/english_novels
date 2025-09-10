package com.novels.book.storieshd.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.storieshd.activity.read_novel_activity
import com.novels.book.storieshd.databinding.ItemChaptersListBinding
import com.novels.book.storieshd.models.chapters_model

class chapters_adapter(val list: ArrayList<chapters_model>, val activity: Activity) :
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


    class myview(val binding: ItemChaptersListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: chapters_model, activity: Activity) {
            binding.tvChapName.text = model.chapname

            binding.chapButton.setOnClickListener {
                val intent = Intent(activity, read_novel_activity::class.java)
                intent.putExtra("text", model.chaptext)
                intent.putExtra("chap", model.chapname)
                activity.startActivity(intent)
            }

        }
    }
}