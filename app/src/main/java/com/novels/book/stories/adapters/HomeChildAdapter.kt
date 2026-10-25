package com.novels.book.stories.adapters

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.activity.NovelDetailsScreen
import com.novels.book.stories.databinding.ItemNovelFeaturedLayoutBinding
import com.novels.book.stories.databinding.ItemNovelHomeLayoutBinding
import com.novels.book.stories.models.NovelsList
import com.novels.book.stories.utils.Admobutils
import java.util.Locale

class HomeChildAdapter(
    val list: List<NovelsList>,
    val activity: Activity,
    private val isFeatured: Boolean = false
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    companion object {
        private const val TYPE_NORMAL = 0
        private const val TYPE_FEATURED = 1

        private val COLOR_ONGOING = Color.rgb(166, 96, 21)
        private val COLOR_COMPLETED = Color.rgb(52, 120, 84)
        private val COLOR_UNKNOWN = Color.rgb(117, 105, 96)
    }

    data class NovelInfo(
        val author: String,
        val rating: String,
        val views: String,
        val status: String,
        val statusColor: Int
    )

    /*
     * Agar model ke field names different hain,
     * sirf yahan author, rate, views aur status replace karo.
     */
    private fun novelInfo(model: NovelsList): NovelInfo {
        val author = cleanText(model.author)
        val rating = formatRating(model.rate)
        val views = formatViews(model.views)
        val rawStatus = cleanText(model.status)

        val (status, color) = when (
            rawStatus.lowercase(Locale.ROOT)
        ) {
            "completed", "complete" ->
                "Completed" to COLOR_COMPLETED

            "ongoing", "on-going", "on going" ->
                "Ongoing" to COLOR_ONGOING

            else ->
                "" to COLOR_UNKNOWN
        }

        return NovelInfo(
            author = author,
            rating = rating,
            views = views,
            status = status,
            statusColor = color
        )
    }

    override fun getItemViewType(position: Int): Int {
        return if (isFeatured) TYPE_FEATURED else TYPE_NORMAL
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)

        return when (viewType) {
            TYPE_FEATURED -> FeaturedViewHolder(
                ItemNovelFeaturedLayoutBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )

            else -> myview(
                ItemNovelHomeLayoutBinding.inflate(
                    inflater,
                    parent,
                    false
                )
            )
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {
        val model = list[position]
        val info = novelInfo(model)

        when (holder) {
            is FeaturedViewHolder -> holder.bind(model)
            is myview -> holder.bind(model, info)
        }
    }

    override fun getItemCount(): Int = list.size

    private fun openNovel(model: NovelsList) {
        Admobutils.handleClick(
            activity,
            activity.getString(R.string.INTERSID)
        ) {
            val intent = Intent(
                activity,
                NovelDetailsScreen::class.java
            ).apply {
                putExtra("name", model.title)
                putExtra("id", model.id)
            }

            activity.startActivity(intent)
        }
    }

    inner class myview(
        val binding: ItemNovelHomeLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        internal fun bind(model: NovelsList, info: NovelInfo) {
            binding.apply {
                tvNovelTitle.text = cleanText(model.title)

                // Author
                tvNovelMeta.text = if (info.author.isNotEmpty()) {
                    "${info.author}"
                } else {
                    "Unknown author"
                }

                // Rating
                tvNovelRating.text = info.rating
                tvNovelRating.contentDescription =
                    "Rating: ${info.rating}"

                // Views
                tvNovelViews.text = if (info.views.isNotEmpty()) {
                    info.views
                } else {
                    "— views"
                }

                // Always reset status when binding recycled views.
                tvNovelStatus.text = info.status
                tvNovelStatus.setTextColor(Color.WHITE)

                cardNovelStatus.setCardBackgroundColor(
                    info.statusColor
                )

                cardNovelStatus.visibility =
                    if (info.status.isNotEmpty()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                Glide.with(ivNovelCover)
                    .load(model.cover_image)
                    .placeholder(R.drawable.ic_placeholder_port)
                    .error(R.drawable.ic_placeholder_port)
                    .centerCrop()
                    .into(ivNovelCover)

                root.setOnClickListener {
                    openNovel(model)
                }
            }
        }
    }

    inner class FeaturedViewHolder(
        val binding: ItemNovelFeaturedLayoutBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(model: NovelsList) {
            val info = novelInfo(model)

            binding.apply {
                // Urdu title
                tvFeaturedTitle.text = cleanText(model.title)

                // Only Urdu author here
                tvFeaturedMeta.text = if (info.author.isNotEmpty()) {
                    "از ${info.author}"
                } else {
                    "نامعلوم مصنف"
                }

                tvFeaturedMeta.visibility = View.VISIBLE
                tvFeaturedMeta.maxLines = 1

                // Separate rating
                tvFeaturedRating.text = info.rating

                // Only number with K; eye icon comes from XML
                tvFeaturedViews.text = info.views

                // Status text and background
                tvFeaturedStatus.text = info.status
                tvFeaturedStatus.setTextColor(Color.WHITE)

                cardFeaturedStatus.setCardBackgroundColor(
                    info.statusColor
                )

                cardFeaturedStatus.visibility =
                    if (info.status.isNotBlank()) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }

                Glide.with(ivFeaturedCover)
                    .load(model.cover_image)
                    .placeholder(R.drawable.placeholder_novel)
                    .error(R.drawable.placeholder_novel)
                    .centerCrop()
                    .into(ivFeaturedCover)

                Glide.with(ivFeaturedBg)
                    .load(model.cover_image)
                    .placeholder(R.drawable.placeholder_novel)
                    .error(R.drawable.placeholder_novel)
                    .centerCrop()
                    .into(ivFeaturedBg)

                cardFeatured.setOnClickListener {
                    openNovel(model)
                }

                tvReadFeatured.setOnClickListener {
                    openNovel(model)
                }
            }
        }
    }

    private fun cleanText(value: Any?): String {
        return value?.toString()
            ?.trim()
            ?.takeUnless {
                it.isEmpty() || it.equals("null", ignoreCase = true)
            }
            .orEmpty()
    }

    private fun formatRating(value: Any?): String {
        val raw = cleanText(value)
        val number = raw.toDoubleOrNull()
            ?.takeIf { it.isFinite() && it in 0.0..5.0 }
            ?: return "—"

        return String.format(Locale.US, "%.1f", number)
    }

    private fun formatViews(value: Any?): String {
        val raw = cleanText(value)
            .replace(",", "")
            .trim()

        // Already formatted values, e.g. 8.2K
        val number = if (raw.endsWith("K", ignoreCase = true)) {
            raw.dropLast(1).toDoubleOrNull()?.times(1_000)
        } else {
            raw.toDoubleOrNull()
        }

        val validNumber = number
            ?.takeIf { it.isFinite() && it >= 0 }
            ?: return "0K"

        return "${compactNumber(validNumber / 1_000)}K"
    }

    private fun compactNumber(value: Double): String {
        return String.format(Locale.US, "%.1f", value)
            .removeSuffix(".0")
    }
}