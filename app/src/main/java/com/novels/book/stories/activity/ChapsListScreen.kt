package com.novels.book.stories.activity

import android.app.Dialog
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModelProvider
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.DownloadViewModell
import com.novels.book.stories.adapters.ChapsListAdapter
import com.novels.book.stories.databinding.ActivityChapsListScreenBinding
import com.novels.book.stories.interfaces.EpisodeClickListner
import com.novels.book.stories.models.ChapDetails
import com.novels.book.stories.models.NovelDetails
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.response_class.Response
import com.novels.book.stories.room_db.App_Db
import com.novels.book.stories.room_db.entity.download_chapter
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.utils.PrefUtils
import com.novels.book.stories.utils.RewardAdUtils
import com.novels.book.stories.viewmodel_factory.DownViewModelFac

class ChapsListScreen : BaseActivity() , EpisodeClickListner {
    lateinit var binding: ActivityChapsListScreenBinding

    val chap_list: ArrayList<ChapDetails> = ArrayList()

    lateinit var chap_adapter: ChapsListAdapter
    lateinit var model_data: NovelDetails


    lateinit var repo: DownloadRepository
    lateinit var viewmodel: DownloadViewModell
    val down_chap_list: ArrayList<download_chapter> = ArrayList()

    




    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChapsListScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ///// edge to edge
        setupEdgeToEdge(binding.root)


        //// native ad
        Admobutils.loadNativeAd(this@ChapsListScreen,getString(R.string.NATIVEID))


        //// getting download

        /// back button
        binding.toolBar.toolbarBackBtn.setOnClickListener { Admobutils.handleClick(this, getString(R.string.INTERSID))
        {finish() }}
        /// add text to no found
        binding.notFoundLayout.notFText.text="Episodes not Found"



        /// get novel
        model_data = intent.getSerializableExtra("novel") as NovelDetails
        binding.toolBar.tvToolbarTitle.text=model_data.title
        val templist=model_data?.episodes
        templist?.forEach {
            chap_list.add(it)
        }
        /// init adapter
        if (!chap_list.isEmpty())
        {
            binding.loadingLayout.root.visibility= View.GONE
            binding.notFoundLayout.root.visibility= View.GONE
            binding.mainLayout.visibility= View.VISIBLE
            chap_adapter= ChapsListAdapter(chap_list,this@ChapsListScreen)
            binding.rcvChaps.adapter=chap_adapter
        }
        else
        {
            binding.loadingLayout.root.visibility= View.GONE
            binding.notFoundLayout.root.visibility= View.VISIBLE
            binding.mainLayout.visibility= View.GONE
        }


        //// fav repo
        val database = App_Db.getDB(this@ChapsListScreen)
        repo = DownloadRepository(database.down_nov_dao())
        viewmodel = ViewModelProvider(
            this@ChapsListScreen,
            DownViewModelFac(repo)
        )[DownloadViewModell::class.java]

        if (model_data.id != 0) {
            viewmodel.getChapDown(model_data.id)
        }
        init_observers()
    }

    override fun onEpisodeClick(position: Int) {
        val unlockedUntil = PrefUtils.getUnlockedUntil(this, model_data.id)
        if (position <= unlockedUntil) {
            OpenReadScreen(position)
        } else {
            RewardAdUtils.checkAndShow(this,
                onAdReady = {
                    showUnlockDialog(position)
                },
                onAdNotAvailable = {
                    OpenReadScreen(position)
                }
            )
        }

    }

    fun OpenReadScreen(position: Int)
    {
        val intent = Intent(this@ChapsListScreen, ReadNovelScreen::class.java)
        intent.putExtra("position", position)
        intent.putExtra("novel", model_data)
        startActivity(intent)
    }

    private fun showUnlockDialog(position: Int) {
        val dialog = Dialog(this, R.style.rounddialog)
        dialog.window?.setBackgroundDrawableResource(
            android.R.color.transparent
        )
        dialog.setContentView(R.layout.item_watch_ad_dialog)

        dialog.findViewById<Button>(R.id.btnWatchAd).setOnClickListener {
            dialog.dismiss()
            RewardAdUtils.showRewardAd(
                this,
                onRewardEarned = {
                    val current = PrefUtils.getUnlockedUntil(this, model_data.id)
                    val newLimit = maxOf(current, position + 2)
                    PrefUtils.setUnlockedUntil(this, model_data.id, newLimit)
                },
                onNavigateNext = {
                    OpenReadScreen(position) // ✅ NOW opens AFTER ad dismiss
                }
            )
        }

        dialog.findViewById<TextView>(R.id.btnMaybeLater).setOnClickListener {
            dialog.dismiss()
        }

        dialog.show()
    }

    fun init_observers() {
        viewmodel.chapDownLD.observe(this@ChapsListScreen)
        {
            when (it) {
                is Response.Success -> {

                    val templist = it.data
                    down_chap_list.clear()
                    templist?.forEach {
                        down_chap_list.add(it)
                    }
                    val down_count=down_chap_list.size
                    val total_count=chap_list.size
                    val remaining=total_count-down_count
                    val percent =
                        ((down_count.toFloat() / total_count.toFloat()) * 100).toInt()

                    binding.progressLayout.progressBar.max=total_count
                    binding.progressLayout.progressBar.progress=down_count
                    binding.progressLayout.textPercentage.text = "$percent%"
                    binding.progressLayout.textCompleted.text = down_count.toString()
                    binding.progressLayout.tvChapsCount.text = total_count.toString()
                    binding.progressLayout.textRemaining.text = remaining.toString()
                }

                is Response.Error -> {}
                is Response.Loading -> {Log.d("prog", "id loading")}
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (model_data.id != 0) {
            viewmodel.getChapDown(model_data.id)
        }
    }
}