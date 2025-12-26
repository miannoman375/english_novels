package com.novels.book.stories.fragment

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.content.ContextCompat
import com.novels.book.stories.activity.MainActivity
import com.novels.book.stories.R
import com.novels.book.stories.databinding.FragmentOnBoardBinding
import com.novels.book.stories.utils.PrefUtils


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
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding= FragmentOnBoardBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setHasOptionsMenu(true)

        requireActivity().window.statusBarColor =
            ContextCompat.getColor(requireContext(), R.color.app_background)

        val position = arguments?.getInt(LAYOUT_ID, -1) ?: -1

        val images = arrayOf(
            R.drawable.ob_img_1,
            R.drawable.ob_img_2,
            R.drawable.ob_img_3
        )

        val titles = arrayOf(
            getString(R.string.ob_title_1),
            getString(R.string.ob_title_2),
            getString(R.string.ob_title_3)
        )

        val descs = arrayOf(
            getString(R.string.ob_disc_1),
            getString(R.string.ob_disc_2),
            getString(R.string.ob_disc_3)
        )

        if (position in images.indices) {
            binding.ivIntro.setImageResource(images[position])
            binding.tvBooksTitle.text = titles[position]
            binding.tvBookDesc.text = descs[position]
        }

        if (position == 2) {
            binding.startButton.visibility = View.VISIBLE
            binding.ivIntro.setPadding(0, 0, 0, 0)
        } else {
            binding.startButton.visibility = View.GONE
            binding.view.visibility = View.VISIBLE
        }

        binding.startButton.setOnClickListener {
            PrefUtils.setFirstTimeFalse(requireContext())
            val intent = Intent(requireActivity(), MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

}