package com.novels.book.stories.fragment

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.View_mode.FavViewModel
import com.novels.book.stories.adapters.FavScreenAdapter
import com.novels.book.stories.databinding.FragmentFavFragmentBinding
import com.novels.book.stories.repository.FavRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.App_Db
import com.novels.book.stories.room_db.entity.fav_novel
import com.novels.book.stories.viewmodel_factory.FavViewModelFac

class FavFragment : Fragment() {

    lateinit var binding: FragmentFavFragmentBinding

    lateinit var adapter: FavScreenAdapter
    val fav_list: ArrayList<fav_novel> = ArrayList()

    lateinit var favrepo: FavRepository
    lateinit var fav_viewmodel: FavViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = FragmentFavFragmentBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ///// toolbar text
        binding.toolbar.toolbarText.text="Favorites"

        /// add text to no found
        binding.notFoundLayout.notFText.text="No Favorites Yet"

        //// init adapter
        adapter = FavScreenAdapter(fav_list, requireActivity())
        binding.rcvFav.adapter = adapter

        //// fav repo
        val database = App_Db.getDB(requireActivity())
        favrepo = FavRepository(database.fav_nov_dao())
        fav_viewmodel = ViewModelProvider(
            requireActivity(),
            FavViewModelFac(favrepo)
        )[FavViewModel::class.java]
//        fav_viewmodel.LoadFavNovels()
//         init observer
        init_observer()
    }



    private fun init_observer() {
        fav_viewmodel.favNovelLD.observe(viewLifecycleOwner) { response ->

            when (response) {
                is Response.Success -> {
                    fav_list.clear()

                    response.data?.let {
                        fav_list.addAll(it)
                    }

                    adapter.notifyDataSetChanged()

                    binding.loadingLayout.root.visibility = View.GONE

                    if (fav_list.isEmpty()) {
                        binding.rcvFav.visibility = View.GONE

                        binding.notFoundLayout.notFText.text =
                            "No favorites yet.\nSave novels you love to find them here."

                        binding.notFoundLayout.root.visibility = View.VISIBLE
                    } else {
                        binding.notFoundLayout.root.visibility = View.GONE
                        binding.rcvFav.visibility = View.VISIBLE
                    }
                }

                is Response.Loading -> {
                    binding.loadingLayout.root.visibility = View.VISIBLE
                    binding.notFoundLayout.root.visibility = View.GONE
                    binding.rcvFav.visibility = View.GONE
                }

                is Response.Error -> {
                    binding.loadingLayout.root.visibility = View.GONE
                    binding.rcvFav.visibility = View.GONE

                    binding.notFoundLayout.notFText.text =
                        "Unable to load favorites.\nPlease try again."

                    binding.notFoundLayout.root.visibility = View.VISIBLE
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        fav_viewmodel.LoadFavNovels()
    }
}