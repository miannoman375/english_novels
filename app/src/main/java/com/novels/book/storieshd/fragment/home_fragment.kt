package com.novels.book.storieshd.fragment

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.bumptech.glide.Glide
import com.novels.book.storieshd.Apis.RetrofitClient
import com.novels.book.storieshd.View_mode.App_view_model
import com.novels.book.storieshd.View_mode.home_view_model
import com.novels.book.storieshd.activity.detail_novel_activity
import com.novels.book.storieshd.adapters.home_adapter
import com.novels.book.storieshd.databinding.FragmentHomeFragmentBinding
import com.novels.book.storieshd.models.home_model_catag
import com.novels.book.storieshd.models.novels_list_model
import com.novels.book.storieshd.repository.HomeRpo
import com.novels.book.storieshd.repository.app_repo
import com.novels.book.storieshd.response_class.response
import com.novels.book.storieshd.viewmodel_factory.app_view_model_fac
import com.novels.book.storieshd.viewmodel_factory.home_view_model_fac
import kotlin.collections.forEach

class home_fragment : Fragment() {

    lateinit var binding: FragmentHomeFragmentBinding

    lateinit var repo: HomeRpo
    lateinit var viewmodel: home_view_model

    val home_list: ArrayList<home_model_catag> = ArrayList()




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

        repo= HomeRpo(RetrofitClient.api)
        viewmodel= ViewModelProvider(requireActivity(), home_view_model_fac(repo))[home_view_model::class.java]
        viewmodel.load_home()
        gethomedata()
//        repo = app_repo()
//        viewmodel = ViewModelProvider(
//            requireActivity(),
//            app_view_model_fac(repo)
//        )[App_view_model::class.java]
//        viewmodel.loadAppdata()
//
//        getdata()

    }

    private fun gethomedata()
    {
        viewmodel.home_content.observe(viewLifecycleOwner)
        {
            when(it)
            {
                is response.success ->{
                    val templist=it.data
                    home_list.clear()
                    templist?.forEach {
                        home_list.add(it)
                    }
                    Log.d("frag_data", "novels list ${home_list.size}")
                }
                is response.error_class ->{}
                is response.loading_clas ->{}
            }
        }
    }

//    private fun getdata() {
//        viewmodel.appLiveData.observe(viewLifecycleOwner)
//        {
//            when (it) {
//                is response.success -> {
//                    binding.shimmerLayout.visibility= View.GONE
//                    binding.mainLayout.visibility=View.VISIBLE
//                    val novel_data = it.data
//                    Log.d("week", "${it.data?.weeknovel?.bname.toString()} + ")
//                    binding.weekTitle.text = it.data?.weeknovel?.bname.toString()
//                    binding.weekAuther.text = it.data?.weeknovel?.aname.toString()
//                    Glide.with(requireActivity()).load(it.data?.weeknovel?.imglink.toString())
//                        .into(binding.novelImg)
//                    binding.readButton.setOnClickListener {
//                        val intent = Intent(requireActivity(), detail_novel_activity::class.java)
//                        intent.putExtra("novel", novel_data?.weeknovel)
//                        requireActivity().startActivity(intent)
//                    }
//                    val templist=it.data?.homedata?.novels
//                    chap_list.clear()
//                    templist?.forEach{
//                        chap_list.add(it)
//                    }
//                    val adapter = home_adapter(chap_list,requireActivity())
//                    binding.homeRcv.adapter=adapter
//                }
//
//                is response.error_class -> {}
//                is response.loading_clas -> {}
//            }
//        }
//    }


}