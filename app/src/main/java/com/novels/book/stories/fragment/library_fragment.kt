package com.novels.book.stories.fragment


import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.novels.book.stories.Apis.RetrofitClient
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.library_view_model
import com.novels.book.stories.adapters.Library_adapter
import com.novels.book.stories.databinding.FragmentLibraryFragmentBinding
import com.novels.book.stories.models.Novel
import com.novels.book.stories.repository.LibraryRepo
import com.novels.book.stories.response_class.response
import com.novels.book.stories.viewmodel_factory.library_view_model_fac


class library_fragment : Fragment() {

    lateinit var binding: FragmentLibraryFragmentBinding

    lateinit var repo: LibraryRepo
    lateinit var viewmodel: library_view_model

    val libary_list: ArrayList<Novel> = ArrayList()


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentLibraryFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility= View.VISIBLE
        binding.libraryRcv.visibility=View.GONE
        binding.topTextLayout.visibility=View.GONE
        repo = LibraryRepo(RetrofitClient.api)
        viewmodel = ViewModelProvider(
            requireActivity(),
            library_view_model_fac(repo)
        )[library_view_model::class.java]
        viewmodel.get_library_data()
        getdata()
    }

    private fun getdata() {
        viewmodel.library_content.observe(viewLifecycleOwner) {
            when (it) {
                is response.success -> {
                    binding.shimmerLayout.visibility= View.GONE
                    binding.topTextLayout.visibility=View.VISIBLE
                    binding.libraryRcv.visibility=View.VISIBLE
                    val data = it.data
                    libary_list.clear()
                    data?.results?.forEach { novel ->
                        if (novel.category_name.equals("Library")) {
                            libary_list.add(novel)
                        }
                    }
//                    val adapter = Library_adapter(libary_list, requireActivity())
                    val adapter = Library_adapter(libary_list, requireActivity()){ novel ->
                        val bundle = Bundle()
                        bundle.putInt("novelId", novel.id)
                        findNavController().navigate(R.id.novel_detail_fragment,bundle)
                    }
                    binding.libraryRcv.adapter = adapter
                }

                is response.loading_clas -> {
                    Log.d("lib", "Library loading")
                }

                is response.error_class -> {
                    Log.d("lib", it.error.toString())
                }
            }
        }
    }
}