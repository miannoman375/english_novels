package com.novels.book.stories.activity

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.DownloadViewModell
import com.novels.book.stories.adapters.DownChapsListAdapter
import com.novels.book.stories.databinding.ActivityDownloadedChapsListScreenBinding
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.App_Db
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.viewmodel_factory.DownViewModelFac

class DownloadedChapsScreen : BaseActivity() {
    lateinit var binding: ActivityDownloadedChapsListScreenBinding
    lateinit var repo: DownloadRepository
    lateinit var viewmodel: DownloadViewModell

    lateinit var adapter: DownChapsListAdapter

    protected override val enableInternetListener: Boolean = false
    val chap_list: ArrayList<download_chapter> = ArrayList()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDownloadedChapsListScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ///// edge to edge
        setupEdgeToEdge(binding.root)

        ///// banner ad
        Admobutils.BannerAd(this, getString(R.string.BANNERID))


        ///// back button
        binding.toolbar.toolbarBackBtn.setOnClickListener { Admobutils.handleClick(this, getString(R.string.INTERSID))
        {finish() }}

        val id = intent.getIntExtra("id", 0)
        val name = intent.getStringExtra("name")
        binding.toolbar.tvToolbarTitle.text=name


        //// init adapter
        adapter = DownChapsListAdapter(chap_list,name.toString(), this@DownloadedChapsScreen)
        binding.rcvChaps.adapter = adapter

        //// fav repo
        val database = App_Db.getDB(this@DownloadedChapsScreen)
        repo = DownloadRepository(database.down_nov_dao())
        viewmodel = ViewModelProvider(
            this@DownloadedChapsScreen,
            DownViewModelFac(repo)
        )[DownloadViewModell::class.java]

        if (id != 0) {
            viewmodel.getChapDown(id)
        }
        init_bservers()
    }

    fun init_bservers() {
        viewmodel.chapDownLD.observe(this@DownloadedChapsScreen)
        {
            when (it) {
                is Response.Success -> {
                    val templist = it.data
                    chap_list.clear()
                    templist?.forEach {
                        chap_list.add(it)
                    }
                    adapter.notifyDataSetChanged()
                }

                is Response.Error -> {}
                is Response.Loading -> {}
            }
        }
    }
}