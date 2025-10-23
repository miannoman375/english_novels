package com.novels.book.stories.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.home_view_model
import com.novels.book.stories.adapters.chapters_adapter
import com.novels.book.stories.databinding.FragmentEpisodesListFragmentBinding
import com.novels.book.stories.models.Episode
import com.novels.book.stories.models.Novel
import com.novels.book.stories.response_class.response

class home_episodes_list_fragment : Fragment() {
    lateinit var binding: FragmentEpisodesListFragmentBinding

    val chap_list: ArrayList<Episode> = ArrayList()
    private var novelId: Int = -1

    private var novelData: Novel? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            novelId=it.getInt("novelId", -1)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentEpisodesListFragmentBinding.inflate(inflater,container,false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        /// shimmer
        binding.shimmerLayout.startShimmer()
        binding.main.visibility= View.GONE
        binding.shimmerLayout.visibility= View.VISIBLE

        /// custom toolbar
        binding.customToolbar.backBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        /// custom toolbar

        val viewModel= ViewModelProvider(requireActivity())[home_view_model::class.java]
        viewModel.home_content.observe(viewLifecycleOwner){response ->
            if (response is response.success){

                binding.shimmerLayout.stopShimmer()
                binding.main.visibility= View.VISIBLE
                binding.shimmerLayout.visibility= View.GONE

                if(response.data!=null && response.data.isNotEmpty())
                {
                    for(category in response.data!!)
                    {
                        novelData=category.novels.find { novel -> novel.id==novelId }
                        if (novelData!=null) break
                    }
                    novelData?.let {
                        chap_list.clear()
                        val templist=novelData?.episodes
                        templist?.forEach {
                            chap_list.add(it)
                        }
                        binding.customToolbar.toolbarText.text=novelData?.title
                    }

                    if (chap_list.isNotEmpty())
                    {
                        val adapter= chapters_adapter(chap_list,requireActivity()){episode ->
                            val bundle = Bundle()
                            bundle.putInt("novelId", novelId)
                            bundle.putInt("episodeId", episode.id)
                            runCatching {
                                findNavController().navigate(R.id.home_read_novel_fragment, bundle)
                            }
                        }
                        binding.chapterRcv.adapter=adapter
                    }

                }
            }
        }
    }

}