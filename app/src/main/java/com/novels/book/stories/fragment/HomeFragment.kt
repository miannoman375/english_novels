package com.novels.book.stories.fragment

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.Apis.RetrofitClient
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.HomeViewModel
import com.novels.book.stories.adapters.CategNovelListAdapter
import com.novels.book.stories.adapters.HomeCategsAdapter
import com.novels.book.stories.databinding.FragmentHomeFragmentBinding
import com.novels.book.stories.models.HomeCategory
import com.novels.book.stories.models.NovelsList
import com.novels.book.stories.repository.NovelsNetworkRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.viewmodel_factory.HomeViewModelFac
import kotlin.collections.forEach

class HomeFragment : Fragment() {

    lateinit var binding: FragmentHomeFragmentBinding
    lateinit var repo: NovelsNetworkRepository
    lateinit var viewmodel: HomeViewModel

    val slider_list: ArrayList<NovelsList> = ArrayList()
    val homeCategList: ArrayList<HomeCategory> = ArrayList()

    lateinit var searchadapter: CategNovelListAdapter


    val search_list: ArrayList<NovelsList> = ArrayList()

    lateinit var HomeCategAdapter: HomeCategsAdapter

    private var isHomeLoaded = false
    private var isSliderLoaded = false
    private var isPopularLoaded = false

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentHomeFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repo = NovelsNetworkRepository(RetrofitClient.api)
        viewmodel = ViewModelProvider(
            requireActivity(),
            HomeViewModelFac(repo)
        )[HomeViewModel::class.java]


    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ///// toolbar text
        binding.toolBar.toolbarText.text=getString(R.string.app_name_short)

        /// shimmer
        binding.shimmerLayout.startShimmer()
        binding.MainLayout.visibility = View.GONE
        binding.shimmerLayout.visibility = View.VISIBLE

        // init search adapters
        searchadapter = CategNovelListAdapter(search_list, requireActivity())
        binding.rcvSearchNovels.adapter=searchadapter

        ///// Homeadapter
        HomeCategAdapter = HomeCategsAdapter(homeCategList, requireActivity())
        binding.rcvHomeCategs.adapter = HomeCategAdapter
        init_observers()
        viewmodel.load_home()

        searchNovel()


    }

    fun init_observers() {



        viewmodel.homecategLD.observe(viewLifecycleOwner)
        {
            when (it) {
                is Response.Success -> {
                    val templist = it.data
                    homeCategList.clear()
                    templist?.forEach {
                        homeCategList.add(it)
                    }
                    HomeCategAdapter.notifyDataSetChanged()
                    binding.shimmerLayout.stopShimmer()
                    binding.MainLayout.visibility = View.VISIBLE
                    binding.shimmerLayout.visibility = View.GONE
                }

                is Response.Loading -> {
                    binding.shimmerLayout.startShimmer()
                    binding.MainLayout.visibility = View.GONE
                    binding.shimmerLayout.visibility = View.VISIBLE
                }

                is Response.Error -> {
                    Log.d("res", it.toString())
                    binding.shimmerLayout.stopShimmer()
                    binding.MainLayout.visibility = View.VISIBLE
                    binding.shimmerLayout.visibility = View.GONE
                }
            }
        }

    }


    private fun hideKeyboard() {
        val v = requireActivity().currentFocus ?: return
        val imm =
            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(v.windowToken, 0)
    }

    fun initSearchObservers() {
        viewmodel.searchLD.observe(viewLifecycleOwner) {
            when (it) {
                is Response.Success -> {
                    val templist = it.data
                    search_list.clear()
                    templist?.forEach {
                        search_list.add(it)
                    }
                    if (search_list.isEmpty()) {
                        Log.d("sr", "is empty")
                        binding.notFoundLayout.notFText.text = "Novel Not Found Try Any Other"
                        binding.loadingLayout.root.visibility = View.GONE
                        binding.notFoundLayout.root.visibility = View.VISIBLE
                        binding.rcvSearchNovels.visibility = View.GONE
                    } else {
                        Log.d("sr", "not empty")
                        binding.loadingLayout.root.visibility = View.GONE
                        binding.notFoundLayout.root.visibility = View.GONE
                        binding.rcvSearchNovels.visibility = View.VISIBLE
                        searchadapter.notifyDataSetChanged()
                    }
                }

                is Response.Loading -> {
                    Log.d("sr", "loading")
                    binding.loadingLayout.root.visibility = View.VISIBLE
                    binding.notFoundLayout.root.visibility = View.GONE
                    binding.rcvSearchNovels.visibility = View.GONE
                }

                is Response.Error -> {
                    binding.notFoundLayout.notFText.text = "Novel Not Found Try Any Other"
                    binding.loadingLayout.root.visibility = View.GONE
                    binding.notFoundLayout.root.visibility = View.VISIBLE
                    binding.rcvSearchNovels.visibility = View.GONE

                }
            }
        }
    }


    fun searchNovel() {
        binding.searchLayout.btnSearchSubmit.setOnClickListener {
            Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
            {
                if (binding.searchDataLayout.visibility == View.VISIBLE) {
                    showHomeMode()
                }
                else{
                    if (binding.searchLayout.etSearchInput.text.isEmpty()) {
                        Toast.makeText(
                            requireActivity(),
                            "Please enter a valid query",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        val search_q = binding.searchLayout.etSearchInput.text
                        viewmodel.searchNovel(search_q.toString())
                        showSearchMode()
                        hideKeyboard()
                    }
                }

            }
        }

        binding.searchLayout.etSearchInput.setOnEditorActionListener { v, actionId, event ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                Admobutils.handleClick(requireActivity(), getString(R.string.INTERSID))
                {
                    val query = binding.searchLayout.etSearchInput.text.toString().trim()
                    if (query.isNotEmpty()) {
                        viewmodel.searchNovel(query)
                        hideKeyboard()
                        showSearchMode()
                    } else {
                        Toast.makeText(
                            requireActivity(),
                            "Please enter a valid query",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                true
            } else {
                false
            }
        }
        initSearchObservers()
    }


    private fun showHomeMode() {
        binding.rcvHomeCategs.visibility = View.VISIBLE
        binding.searchDataLayout.visibility = View.GONE

        binding.searchLayout.etSearchInput.text?.clear()
        binding.searchLayout.btnSearchSubmit.setImageResource(R.drawable.ic_search)
    }

    private fun showSearchMode() {
        binding.rcvHomeCategs.visibility = View.GONE
        binding.searchDataLayout.visibility = View.VISIBLE

        binding.searchLayout.btnSearchSubmit.setImageResource(R.drawable.ic_close)
    }

}