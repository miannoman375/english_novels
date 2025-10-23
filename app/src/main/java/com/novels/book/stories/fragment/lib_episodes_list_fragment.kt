package com.novels.book.stories.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.library_view_model
import com.novels.book.stories.adapters.chapters_adapter
import com.novels.book.stories.databinding.FragmentEpisodesListFragmentBinding
import com.novels.book.stories.models.Episode
import com.novels.book.stories.response_class.response

class lib_episodes_list_fragment : Fragment() {
    lateinit var binding: FragmentEpisodesListFragmentBinding

    val chap_list: ArrayList<Episode> = ArrayList()
    private var novelId: Int = -1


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

        ///// shimer
        binding.shimmerLayout.startShimmer()
        binding.main.visibility= View.GONE
        binding.shimmerLayout.visibility= View.VISIBLE

        /// custom toolbar
        binding.customToolbar.backBtn.setOnClickListener {
            requireActivity().onBackPressedDispatcher.onBackPressed()
        }
        /// custom toolbar

        val viewModel= ViewModelProvider(requireActivity())[library_view_model::class.java]
        viewModel.library_content.observe(viewLifecycleOwner){response ->
            if (response is response.success){

                ///// shimer
                binding.shimmerLayout.stopShimmer()
                binding.main.visibility= View.VISIBLE
                binding.shimmerLayout.visibility= View.GONE


                val novel_data=response?.data?.results?.find {it.id == novelId}
                chap_list.clear()
                val templist=novel_data?.episodes
                templist?.forEach {
                    chap_list.add(it)
                }
                binding.customToolbar.toolbarText.text=novel_data?.title

                val adapter= chapters_adapter(chap_list,requireActivity()){episode ->
                    val bundle = Bundle()
                    bundle.putInt("novelId", novelId)
                    bundle.putInt("episodeId", episode.id)
                    findNavController().navigate(R.id.read_novel_fragment, bundle)
                }
                binding.chapterRcv.adapter=adapter
            }
        }
    }

}