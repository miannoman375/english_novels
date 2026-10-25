package com.novels.book.stories.fragment

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.DownloadViewModell
import com.novels.book.stories.adapters.DownloadNovelsAdapter
import com.novels.book.stories.databinding.FragmentDownloadFragmentBinding
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.App_Db
import com.novels.book.stories.room_db.entity.download_novel
import com.novels.book.stories.viewmodel_factory.DownViewModelFac

class DownloadsFragment : Fragment() {
    lateinit var binding: FragmentDownloadFragmentBinding
    lateinit var repo: DownloadRepository
    lateinit var viewmodel: DownloadViewModell
    lateinit var adapter: DownloadNovelsAdapter
    val down_list: ArrayList<download_novel> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //// fav repo
        val database = App_Db.getDB(requireActivity())
        repo = DownloadRepository(database.down_nov_dao())
        viewmodel = ViewModelProvider(
            requireActivity(),
            DownViewModelFac(repo)
        )[DownloadViewModell::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentDownloadFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ///// toolbar text
        binding.toolbar.toolbarText.text="Downloads"

        /// add text to no found
        binding.notFoundLayout.notFText.text="Nothing downloaded yet"

        /////
        adapter = DownloadNovelsAdapter(down_list, requireActivity())
        binding.rcvDown.adapter = adapter


//        viewmodel.getAllDownloads()
        init_observer()
    }

    private fun init_observer() {
        viewmodel.downloadedLD.observe(viewLifecycleOwner) { response ->

            when (response) {
                is Response.Success -> {
                    down_list.clear()

                    response.data?.let {
                        down_list.addAll(it)
                    }

                    adapter.notifyDataSetChanged()

                    binding.loadingLayout.root.visibility = View.GONE

                    if (down_list.isEmpty()) {
                        binding.rcvDown.visibility = View.GONE

                        binding.notFoundLayout.notFText.text =
                            "No downloads yet.\nDownload episodes to enjoy reading offline."

                        binding.notFoundLayout.root.visibility = View.VISIBLE
                    } else {
                        binding.notFoundLayout.root.visibility = View.GONE
                        binding.rcvDown.visibility = View.VISIBLE
                    }
                }

                is Response.Loading -> {
                    binding.loadingLayout.root.visibility = View.VISIBLE
                    binding.notFoundLayout.root.visibility = View.GONE
                    binding.rcvDown.visibility = View.GONE
                }

                is Response.Error -> {
                    binding.loadingLayout.root.visibility = View.GONE
                    binding.rcvDown.visibility = View.GONE

                    binding.notFoundLayout.notFText.text =
                        "Unable to load downloads.\nPlease try again."

                    binding.notFoundLayout.root.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewmodel.getAllDownloads()
    }
}