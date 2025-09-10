package com.novels.book.storieshd.fragment


import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.novels.book.storieshd.View_mode.App_view_model
import com.novels.book.storieshd.adapters.Library_adapter
import com.novels.book.storieshd.databinding.FragmentLibraryFragmentBinding
import com.novels.book.storieshd.models.novels_list_model
import com.novels.book.storieshd.repository.app_repo
import com.novels.book.storieshd.response_class.response
import com.novels.book.storieshd.viewmodel_factory.app_view_model_fac


class library_fragment : Fragment() {

    lateinit var binding: FragmentLibraryFragmentBinding

    lateinit var repo: app_repo
    lateinit var viewmodel: App_view_model

    val chap_list: ArrayList<novels_list_model> = ArrayList()



    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding= FragmentLibraryFragmentBinding.inflate(inflater,container,false)
        return binding.root
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility= View.VISIBLE
        binding.libraryRcv.visibility=View.GONE
        repo = app_repo()
        viewmodel = ViewModelProvider(
            requireActivity(),
            app_view_model_fac(repo)
        )[App_view_model::class.java]
        viewmodel.loadAppdata()
        binding.apply {
            getdata()
        }
    }

    private fun getdata() {
        viewmodel.appLiveData.observe(viewLifecycleOwner)
        {
            when (it) {
                is response.success -> {

                    binding.shimmerLayout.visibility= View.GONE
                    binding.libraryRcv.visibility=View.VISIBLE

                    val templist=it.data?.librarydata?.novels
                    chap_list.clear()
                    templist?.forEach{
                        chap_list.add(it)
                    }
                    val adapter= Library_adapter(chap_list, requireActivity())
                    binding.libraryRcv.adapter=adapter
                }

                is response.error_class -> {}
                is response.loading_clas -> {}
            }
        }
    }
}