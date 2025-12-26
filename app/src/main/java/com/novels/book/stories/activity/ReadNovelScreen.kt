package com.novels.book.stories.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.cardview.widget.CardView
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.novels.book.stories.R
import com.novels.book.stories.View_mode.ReaderViewModel
import com.novels.book.stories.databinding.ActivityReadNovelScreenBinding
import com.novels.book.stories.models.NovelDetails
import com.novels.book.stories.repository.DownloadRepository
import com.novels.book.stories.room_db.App_Db
import com.novels.book.stories.utils.Admobutils
import com.novels.book.stories.viewmodel_factory.ReaderVewModelFac
import kotlinx.coroutines.launch

class ReadNovelScreen : BaseActivity() {

    lateinit var binding: ActivityReadNovelScreenBinding

    lateinit var repo: DownloadRepository

    private lateinit var novelData: NovelDetails
    private var position = 0
    lateinit var viewmodel: ReaderViewModel


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReadNovelScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        //////
        setupEdgeToEdge(binding.root)

        ///// banner ad
        Admobutils.BannerAd(this@ReadNovelScreen, getString(R.string.BANNERID))

        binding.toolBar.backBtn.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { finish() }
        }


        //// fav repo
        val database = App_Db.getDB(this@ReadNovelScreen)
        repo = DownloadRepository(database.down_nov_dao())

        position = intent.getIntExtra("position", -1)
        novelData = intent.getSerializableExtra("novel") as NovelDetails

        //// toolbar text
        binding.toolBar.tvToolbarTitle.text=novelData.title


        initViewModel()
        observeData()
        loadCurrentChapter()

        binding.nextButton.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { goNext() }
        }
        binding.privButton.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { goPrevious() }
        }

        binding.toolBar.settingButton.setOnClickListener { openReaderSettingsBottomSheet() }
    }


    private fun initViewModel() {
        val dao = App_Db.getDB(this).down_nov_dao()
        val repo = DownloadRepository(dao)
        viewmodel = ViewModelProvider(
            this,
            ReaderVewModelFac(repo, this)
        )[ReaderViewModel::class.java]
    }

    private fun observeData() {
        viewmodel.chapterText.observe(this) {
            binding.chapterContentTxt.text = it
            binding.readerScrollBar.post {
                binding.readerScrollBar.scrollTo(0, 0)
                binding.readerScrollBar.clearFocus()
                binding.chapterContentTxt.requestFocus()
            }
        }
        viewmodel.isLoading.observe(this) {
            if (it) {
                binding.loadingLayout.root.visibility = View.VISIBLE
            } else {
                binding.loadingLayout.root.visibility = View.GONE
            }
        }
    }

    private fun loadCurrentChapter() {
        lifecycleScope.launch {
            viewmodel.loadChapter(novelData, position)
        }
    }

    private fun goNext() {
        if (position < novelData.episodes.size - 1) {
            position++
            loadCurrentChapter()
        }
    }

    private fun goPrevious() {
        if (position > 0) {
            position--
            loadCurrentChapter()
        }
    }

    ////setting
    @SuppressLint("MissingInflatedId")
    private fun openReaderSettingsBottomSheet() {
        val bottomSheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.item_reader_screen_bottom_sheet, null)
        bottomSheet.setContentView(view)

        val textSizeSeek = view.findViewById<SeekBar>(R.id.textSizeSeekBar)
        val lineSpacingSeek = view.findViewById<SeekBar>(R.id.lineSpacingSeekBar)

        val close_button = view.findViewById<CardView>(R.id.close_bottom_btn)

        close_button.setOnClickListener { bottomSheet.dismiss() }

        // Default values
        textSizeSeek.progress = 18
        lineSpacingSeek.progress = 10

        // TEXT SIZE CHANGE
        textSizeSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val size = 12 + progress
                binding.chapterContentTxt.textSize = size.toFloat()
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // LINE SPACING CHANGE
        lineSpacingSeek.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val spacing = 1f + (progress / 20f)
                binding.chapterContentTxt.setLineSpacing(0f, spacing)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        bottomSheet.show()
    }
}