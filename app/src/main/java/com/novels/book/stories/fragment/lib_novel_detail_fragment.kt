package com.novels.book.stories.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.library_view_model
import com.novels.book.stories.databinding.FragmentNovelDetailFragmentBinding
import com.novels.book.stories.response_class.response


class lib_novel_detail_fragment : Fragment() {

    lateinit var binding: FragmentNovelDetailFragmentBinding

    private var novelId: Int = -1


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            novelId = it.getInt("novelId", -1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentNovelDetailFragmentBinding.inflate(inflater,container,false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.shimmerLayout.startShimmer()
        binding.mainlayout.visibility= View.GONE
        binding.shimmerLayout.visibility= View.VISIBLE

        /// custom toolbar
        binding.customToolbar.backBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        binding.customToolbar.toolbarText.text="Novel Details"
        /// custom toolbar

        val viewmodel = ViewModelProvider(requireActivity())[library_view_model::class.java]
        viewmodel.library_content.observe(viewLifecycleOwner){response ->
            if (response is response.success)
            {
                binding.shimmerLayout.stopShimmer()
                binding.mainlayout.visibility= View.VISIBLE
                binding.shimmerLayout.visibility= View.GONE

                val novel_data=response?.data?.results?.find {it.id == novelId}
                novel_data?.let { novel ->
                    Glide.with(this).load(novel.image.toString())
                        .into(binding.novelImage)
                    binding.nameText.text=novel.title.toString()
                    binding.autherText.text=novel.auther.toString()
                    binding.summaryText.text=novel.summary.toString()
                    val chaps =novel.episodes.size.toString()
                    binding.chapterText.text="Episodes : ${chaps}"
                    binding.readButton.setOnClickListener {
                        val bundle = Bundle()
                        bundle.putInt("novelId", novel.id)
                        findNavController().navigate(R.id.episodes_list_fragment,bundle)
                    }
                }
            }
        }
    }

}