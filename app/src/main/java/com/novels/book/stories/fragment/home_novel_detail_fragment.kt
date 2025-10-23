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
import com.novels.book.stories.View_mode.home_view_model
import com.novels.book.stories.databinding.FragmentNovelDetailFragmentBinding
import com.novels.book.stories.models.Novel
import com.novels.book.stories.response_class.response


class home_novel_detail_fragment : Fragment() {

    lateinit var binding: FragmentNovelDetailFragmentBinding

    private var novelId: Int = -1

    private var novelData: Novel? = null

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

        val viewmodel = ViewModelProvider(requireActivity())[home_view_model::class.java]
        viewmodel.home_content.observe(viewLifecycleOwner){response ->
            when(response)
            {
                is response.success ->{
                    binding.shimmerLayout.stopShimmer()
                    binding.mainlayout.visibility= View.VISIBLE
                    binding.shimmerLayout.visibility= View.GONE

                    if(response.data!=null && response.data.isNotEmpty())
                    {
                        for(category in response.data!!)
                        {
                            novelData=category.novels.find { novel -> novel.id==novelId }
                            if (novelData!=null) break
                        }
                        novelData?.let {
//                            binding.main.visibility= View.VISIBLE
//                            binding.shimmerLayout.visibility= View.GONE
                            showNovelData(novel = it)}
                    }
                }
                is response.loading_clas->{
//                    binding.shimmerLayout.startShimmer()
//                    binding.main.visibility= View.GONE
//                    binding.shimmerLayout.visibility= View.VISIBLE
                }
                is response.error_class->{}
            }
//            if (response is response.success)
//            {
//                binding.shimmerLayout.stopShimmer()
//                binding.main.visibility= View.VISIBLE
//                binding.shimmerLayout.visibility= View.GONE
//
//                if(response.data!=null && response.data.isNotEmpty())
//                {
//                    for(category in response.data!!)
//                    {
//                        novelData=category.novels.find { novel -> novel.id==novelId }
//                        if (novelData!=null) break
//                    }
//                    novelData?.let { novel ->
//                        Glide.with(this).load(novel.image.toString())
//                            .into(binding.novelImage)
//                        binding.nameText.text=novel.title.toString()
//                        binding.autherText.text=novel.auther.toString()
//                        binding.summaryText.text=novel.summary.toString()
//                        val chaps =novel.episodes.size.toString()
//                        binding.chapterText.text="Episodes : ${chaps}"
//                        binding.readButton.setOnClickListener {
//                            val bundle = Bundle()
//                            bundle.putInt("novelId", novel.id)
//                            findNavController().navigate(R.id.home_episodes_list_fragment,bundle)
//                        }
//                    }
//                }
//            }
        }
    }

    private fun showNovelData(novel: Novel) {
        Glide.with(this).load(novel.image.toString())
            .into(binding.novelImage)
        binding.nameText.text = novel.title.toString()
        binding.autherText.text = novel.auther.toString()
        binding.summaryText.text = novel.summary.toString()
        binding.chapterText.text = "Episodes : ${novel.episodes.size}"

        binding.readButton.setOnClickListener {
            val bundle = Bundle()
            bundle.putInt("novelId", novel.id)
            findNavController().navigate(R.id.home_episodes_list_fragment, bundle)
        }
    }

}