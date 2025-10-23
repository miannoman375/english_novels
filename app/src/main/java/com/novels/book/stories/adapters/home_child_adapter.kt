package com.novels.book.stories.adapters

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ItemNovelImgBinding
import com.novels.book.stories.models.Novel

class home_child_adapter(val list: ArrayList<Novel>, val activity: Activity, val fragment: Fragment) :
    RecyclerView.Adapter<home_child_adapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemNovelImgBinding.inflate(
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
        holder.bind(model, activity,fragment)
    }

    override fun getItemCount() = list.size

    class myview(val binding: ItemNovelImgBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: Novel, activity: Activity,fragment: Fragment) {
            binding.novelName.text = model.title.toString()
            Glide.with(activity).load(model.image).placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_placeholder)
                .into(binding.novelImg)

            binding.root.setOnClickListener {
                val bundle = Bundle()
                bundle.putInt("novelId", model.id)
                fragment.findNavController().navigate(R.id.home_novel_detail_fragment, bundle)
//                val intent = Intent(activity, detail_novel_activity::class.java)
//                intent.putExtra("novel", model)
//                activity.startActivity(intent)
            }
        }
    }
}