package com.novels.book.stories.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.novels.book.stories.View_mode.App_view_model
import com.novels.book.stories.activity.detail_novel_activity
import com.novels.book.stories.adapters.home_adapter
import com.novels.book.stories.databinding.FragmentHomeFragmentBinding
import com.novels.book.stories.models.novels_list_model
import com.novels.book.stories.repository.app_repo
import com.novels.book.stories.response_class.response
import com.novels.book.stories.viewmodel_factory.app_view_model_fac
import kotlin.collections.forEach

class home_fragment : Fragment() {

    lateinit var binding: FragmentHomeFragmentBinding

    lateinit var repo: app_repo
    lateinit var viewmodel: App_view_model

    val chap_list: ArrayList<novels_list_model> = ArrayList()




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
        repo = app_repo()
        viewmodel = ViewModelProvider(
            requireActivity(),
            app_view_model_fac(repo)
        )[App_view_model::class.java]
        viewmodel.loadAppdata()

        getdata()
    }

    private fun getdata() {
        viewmodel.appLiveData.observe(viewLifecycleOwner)
        {
            when (it) {
                is response.success -> {
                    binding.shimmerLayout.visibility= View.GONE
                    binding.mainLayout.visibility=View.VISIBLE
                    val novel_data = it.data
                    Log.d("week", "${it.data?.weeknovel?.bname.toString()} + ")
                    binding.weekTitle.text = it.data?.weeknovel?.bname.toString()
                    binding.weekAuther.text = it.data?.weeknovel?.aname.toString()
                    Glide.with(requireActivity()).load(it.data?.weeknovel?.imglink.toString())
                        .into(binding.novelImg)
                    binding.readButton.setOnClickListener {
                        val intent = Intent(requireActivity(), detail_novel_activity::class.java)
                        intent.putExtra("novel", novel_data?.weeknovel)
                        requireActivity().startActivity(intent)
                    }
                    val templist=it.data?.homedata?.novels
                    chap_list.clear()
                    templist?.forEach{
                        chap_list.add(it)
                    }
                    val adapter = home_adapter(chap_list,requireActivity())
                    binding.homeRcv.adapter=adapter
                }

                is response.error_class -> {}
                is response.loading_clas -> {}
            }
        }
    }


}