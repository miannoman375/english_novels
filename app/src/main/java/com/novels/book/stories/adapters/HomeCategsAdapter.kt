//package com.novels.book.stories.adapters
//
//import android.app.Activity
//import android.content.Intent
//import android.view.LayoutInflater
//import android.view.View
//import android.view.ViewGroup
//import androidx.recyclerview.widget.LinearLayoutManager
//import androidx.recyclerview.widget.RecyclerView
//import com.novels.book.stories.R
//import com.novels.book.stories.activity.NovelsLlistScreen
//import com.novels.book.stories.databinding.ItemHomeCategLayoutBinding
//import com.novels.book.stories.models.HomeCategory
//import com.novels.book.stories.utils.Admobutils
//
//class HomeCategsAdapter(
//    val items: List<HomeCategory>,
//    val activity: Activity
//) : RecyclerView.Adapter<HomeCategsAdapter.AdapterViewHolder>() {
//
//    override fun onCreateViewHolder(
//        parent: ViewGroup,
//        viewType: Int
//    ): AdapterViewHolder {
//        return AdapterViewHolder(
//            ItemHomeCategLayoutBinding.inflate(
//                LayoutInflater.from(parent.context),
//                parent,
//                false
//            )
//        )
//    }
//
//    override fun onBindViewHolder(
//        holder: AdapterViewHolder,
//        position: Int
//    ) {
//        holder.bin_fun(
//            model = items[position],
//            activity = activity,
//            isFeatured = position == 0
//        )
//    }
//
//    override fun getItemCount(): Int = items.size
//
//    class AdapterViewHolder(
//        val binding: ItemHomeCategLayoutBinding
//    ) : RecyclerView.ViewHolder(binding.root) {
//
//        fun bin_fun(
//            model: HomeCategory,
//            activity: Activity,
//            isFeatured: Boolean
//        ) {
//            binding.tvCategName.text = model.name
//
//            val headerVisibility =
//                if (isFeatured) View.GONE else View.VISIBLE
//
//            binding.tvCategName.visibility = headerVisibility
//            binding.tvAllButton.visibility = headerVisibility
//
//            binding.RcvNovel.layoutManager = LinearLayoutManager(
//                binding.root.context,
//                RecyclerView.HORIZONTAL,
//                false
//            )
//
//            binding.RcvNovel.adapter = HomeChildAdapter(
//                list = model.novels,
//                activity = activity,
//                isFeatured = isFeatured
//            )
//
//            binding.tvAllButton.setOnClickListener {
//                Admobutils.handleClick(
//                    activity,
//                    activity.getString(R.string.INTERSID)
//                ) {
//                    val intent = Intent(
//                        activity,
//                        NovelsLlistScreen::class.java
//                    )
//
//                    intent.putExtra("id", model.id)
//                    intent.putExtra("name", model.name)
//                    activity.startActivity(intent)
//                }
//            }
//        }
//    }
//}

package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelsLlistScreen
import com.novels.book.stories.databinding.ItemHomeCategLayoutBinding
import com.novels.book.stories.models.HomeCategory
import com.novels.book.stories.utils.Admobutils

class HomeCategsAdapter(
    val items: List<HomeCategory>,
    val activity: Activity
) : RecyclerView.Adapter<HomeCategsAdapter.AdapterViewHolder>() {

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): AdapterViewHolder {
        return AdapterViewHolder(
            ItemHomeCategLayoutBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(
        holder: AdapterViewHolder,
        position: Int
    ) {
        holder.bin_fun(
            model = items[position],
            activity = activity,
            isFeatured = position == 0
        )
    }

    override fun getItemCount(): Int = items.size

    class AdapterViewHolder(
        val binding: ItemHomeCategLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bin_fun(
            model: HomeCategory,
            activity: Activity,
            isFeatured: Boolean
        ) {
            binding.tvCategName.text = model.name

            val headerVisibility =
                if (isFeatured) View.GONE else View.VISIBLE

            binding.tvCategName.visibility = headerVisibility
            binding.tvAllButton.visibility = headerVisibility

            binding.RcvNovel.layoutManager = LinearLayoutManager(
                binding.root.context,
                RecyclerView.HORIZONTAL,
                false
            )

            binding.RcvNovel.adapter = HomeChildAdapter(
                list = model.novels,
                activity = activity,
                isFeatured = isFeatured
            )

            binding.tvAllButton.setOnClickListener {
                Admobutils.handleClick(
                    activity,
                    activity.getString(R.string.INTERSID)
                ) {
                    val intent = Intent(
                        activity,
                        NovelsLlistScreen::class.java
                    )

                    intent.putExtra("id", model.id)
                    intent.putExtra("name", model.name)
                    activity.startActivity(intent)
                }
            }
        }
    }
}