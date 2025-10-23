package com.novels.book.stories.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.Apis.RetrofitClient
import com.novels.book.stories.View_mode.home_view_model
import com.novels.book.stories.adapters.home_adapter
import com.novels.book.stories.databinding.FragmentHomeFragmentBinding
import com.novels.book.stories.models.home_model_ai
import com.novels.book.stories.repository.HomeRpo
import com.novels.book.stories.response_class.response
import com.novels.book.stories.viewmodel_factory.home_view_model_fac
import kotlin.collections.forEach

class home_fragment : Fragment() {

    lateinit var binding: FragmentHomeFragmentBinding

    lateinit var repo: HomeRpo
    lateinit var viewmodel: home_view_model
    val home_list: ArrayList<home_model_ai> = ArrayList()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.shimmerLayout.startShimmer()
        binding.shimmerLayout.visibility= View.VISIBLE
        binding.mainLayout.visibility=View.GONE

        repo = HomeRpo(RetrofitClient.api)
        viewmodel = ViewModelProvider(
            requireActivity(),
            home_view_model_fac(repo)
        )[home_view_model::class.java]
        viewmodel.load_home()
        gethomedata()
    }

    private fun gethomedata() {
        viewmodel.home_content.observe(viewLifecycleOwner)
        {
            when (it) {
                is response.success -> {
                    binding.shimmerLayout.visibility= View.GONE
                    binding.mainLayout.visibility=View.VISIBLE
                    val templist = it.data
                    home_list.clear()
                    templist?.forEach {
                        if (it.category != "Library") {
                            home_list.add(it)
                        }
                    }
                    val adapter = home_adapter(home_list, requireActivity(),this)
                    binding.homeRcv.adapter = adapter
                    Log.d("frag_data", "novels list ${home_list.size}")
                }

                is response.error_class -> {}
                is response.loading_clas -> {}
            }
        }
    }

}