package com.novels.book.stories.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.databinding.ItemHomeNovelBinding
import com.novels.book.stories.models.Novel
import com.novels.book.stories.models.home_model_ai

class home_adapter(val list: ArrayList<home_model_ai>, val activity: Activity, val fragment: Fragment ) :
    RecyclerView.Adapter<home_adapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemHomeNovelBinding.inflate(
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
        holder.bind(model,activity,fragment)
    }

    override fun getItemCount()=list.size

    class myview(val binding: ItemHomeNovelBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: home_model_ai, activity: Activity, fragment: Fragment)
        {

            binding.txtCatagory.text=model.category
            if (model.novels!=null)
            {
                binding.novelsRcv.setuprcv(model.novels as java.util.ArrayList<Novel>,activity,fragment)
            }
        }

        private fun RecyclerView.setuprcv(list : java.util.ArrayList<Novel>, activity: Activity, fragment: Fragment)
        {
            val adapter= home_child_adapter(list, activity = activity,fragment)
            this.adapter=adapter
        }
    }
}