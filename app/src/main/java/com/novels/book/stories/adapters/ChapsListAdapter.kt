package com.novels.book.stories.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.databinding.ItemEpisodeLayoutBinding
import com.novels.book.stories.interfaces.EpisodeClickListner
import com.novels.book.stories.models.ChapDetails

class ChapsListAdapter(val items : ArrayList<ChapDetails>, val listner: EpisodeClickListner): RecyclerView.Adapter<ChapsListAdapter.AdaptViewHolder>() {
    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdaptViewHolder {
        return AdaptViewHolder(binding = ItemEpisodeLayoutBinding.inflate(LayoutInflater.from(parent.context),parent,false))
    }

    override fun onBindViewHolder(
        holder: AdaptViewHolder,
        position: Int
    ) {
        val model=items[position]
        holder.bin_fun(model,listner,position)
    }

    override fun getItemCount()=items.size

    class AdaptViewHolder(val binding: ItemEpisodeLayoutBinding): RecyclerView.ViewHolder(binding.root)
    {
        fun bin_fun(model: ChapDetails, listner: EpisodeClickListner, pos: Int){

            binding.tvChapName.text=model.title
            binding.root.setOnClickListener {
                listner.onEpisodeClick(pos)
            }
        }
    }
}