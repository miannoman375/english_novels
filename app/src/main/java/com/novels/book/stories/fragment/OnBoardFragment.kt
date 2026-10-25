package com.novels.book.stories.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.novels.book.stories.R
import com.novels.book.stories.databinding.FragmentOnBoardBinding

class OnBoardFragment : Fragment() {

    private var _binding: FragmentOnBoardBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val LAYOUT_ID = "layoutid"

        fun newInstance(layoutId: Int): OnBoardFragment {
            return OnBoardFragment().apply {
                arguments = Bundle().apply {
                    putInt(LAYOUT_ID, layoutId)
                }
            }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentOnBoardBinding.inflate(
            inflater,
            container,
            false
        )

        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val position = (
                arguments?.getInt(LAYOUT_ID, 0) ?: 0
                ).coerceIn(0, 2)

        val images = intArrayOf(
            R.drawable.ob_img_1,
            R.drawable.ob_img_2,
            R.drawable.ob_img_3
        )

        val titles = intArrayOf(
            R.string.ob_title_1,
            R.string.ob_title_2,
            R.string.ob_title_3
        )

        val descriptions = intArrayOf(
            R.string.ob_disc_1,
            R.string.ob_disc_2,
            R.string.ob_disc_3
        )

        binding.ivIntro.setImageResource(images[position])
        binding.tvBooksTitle.setText(titles[position])
        binding.tvBookDesc.setText(descriptions[position])
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }
}