package com.novels.book.storieshd.adapters

import android.app.Activity
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.storieshd.databinding.ItemHomeNovelsListBinding
import com.novels.book.storieshd.models.novel_detail_model
import com.novels.book.storieshd.models.novels_list_model

class Library_adapter(val list: ArrayList<novels_list_model>, val activity: Activity) :
    RecyclerView.Adapter<Library_adapter.myview>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): myview {
        return myview(
            binding = ItemHomeNovelsListBinding.inflate(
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

    class myview(val binding: ItemHomeNovelsListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(model: novels_list_model, activity: Activity)
        {

            binding.txtCatagory.text=model.catag
            if (model.novels!=null)
            {
                binding.novelsRcv.setuprcv(model.novels,activity)
            }
        }

        private fun RecyclerView.setuprcv(list : java.util.ArrayList<novel_detail_model>, activity: Activity)
        {
            val adapter= home_child_adapter(list, activity = activity)
            this.adapter=adapter
        }
    }
}