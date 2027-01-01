package com.novels.book.stories.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.Bundle
import android.text.Layout
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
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
import com.novels.book.stories.utils.InAppReviewUtils
import com.novels.book.stories.utils.PrefUtils
import com.novels.book.stories.utils.ReaderSettingsSheet
import com.novels.book.stories.viewmodel_factory.ReaderVewModelFac
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import java.util.Locale
import kotlin.math.roundToInt

class ReadNovelScreen : BaseActivity() {

    lateinit var binding: ActivityReadNovelScreenBinding

    lateinit var repo: DownloadRepository

    private lateinit var novelData: NovelDetails
    private var position = 0
    private var chapterJob: Job? = null
    private var restoredScroll = 0
    private var navigationPending = false
    override val enableInternetListener: Boolean = false
    lateinit var viewmodel: ReaderViewModel


    private var readerTheme = "day"
    private var readerAlignment = "right"
    private var readerFontSize = 20
    private var readerSpacingProgress = 4

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReadNovelScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupEdgeToEdge(binding.root)

        loadReaderSettings()

        Admobutils.BannerAd(this@ReadNovelScreen, getString(R.string.BANNERID))

        binding.toolBar.backBtn.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { finish() }
        }


        val database = App_Db.getDB(this@ReadNovelScreen)
        repo = DownloadRepository(database.down_nov_dao())

        position = savedInstanceState?.getInt("reader_position")
            ?: intent.getIntExtra("position", 0)
        restoredScroll = savedInstanceState?.getInt("reader_scroll") ?: 0
        val suppliedNovel = intent.getSerializableExtra("novel") as? NovelDetails
        if (suppliedNovel == null || suppliedNovel.episodes.isEmpty()) {
            finish()
            return
        }
        novelData = suppliedNovel
        position = position.coerceIn(novelData.episodes.indices)

        binding.toolBar.tvToolbarTitle.text=novelData.title


        initViewModel()
        loadCurrentChapter()
        observeData()

        binding.nextButton.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { goNext() }
        }
        binding.privButton.setOnClickListener {
            Admobutils.handleClick(this, getString(R.string.INTERSID))
            { goPrevious() }
        }

        binding.readerRetryButton.setOnClickListener { loadCurrentChapter() }

        binding.toolBar.settingButton.setOnClickListener { openReaderSettingsBottomSheet() }
    }


    override fun onSaveInstanceState(outState: Bundle) {
        outState.putInt("reader_position", position)
        outState.putInt("reader_scroll", binding.readerScrollBar.scrollY)
        super.onSaveInstanceState(outState)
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
            if (it.isBlank()) return@observe
            binding.readerScrollBar.post {
                binding.readerScrollBar.scrollTo(0, restoredScroll)
                restoredScroll = 0
                binding.readerScrollBar.clearFocus()
                binding.chapterContentTxt.requestFocus()
            }
        }
        viewmodel.errorMessage.observe(this) { message ->
            binding.readerErrorLayout.visibility = if (message == null) View.GONE else View.VISIBLE
            binding.readerErrorText.text = message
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
        chapterJob?.cancel()
        chapterJob = lifecycleScope.launch {
            viewmodel.loadChapter(novelData, position)
        }
    }

    private fun goNext() {
        if (navigationPending || position >= novelData.episodes.size - 1) return
        navigationPending = true
        InAppReviewUtils.onNextEpisode(this) {
            navigationPending = false
            if (!isFinishing && !isDestroyed && position < novelData.episodes.size - 1) {
                position++
                restoredScroll = 0
                loadCurrentChapter()
            }
        }
    }

    private fun goPrevious() {
        if (!navigationPending && position > 0) {
            restoredScroll = 0
            position--
            loadCurrentChapter()
        }
    }



    private fun openReaderSettingsBottomSheet() {
        ReaderSettingsSheet.show(this) {
            loadReaderSettings()
        }
    }


    private fun loadReaderSettings() {
        readerTheme = PrefUtils.getReaderTheme(this)
            .takeIf { it in setOf("day", "sepia", "night") }
            ?: "day"

        readerAlignment = PrefUtils.getReaderAlignment(this)
            .takeIf { it in setOf("right", "justify", "center") }
            ?: "right"

        val savedSize = PrefUtils.getReaderTextSize(this)

        readerFontSize = if (savedSize.isFinite()) {
            savedSize.roundToInt().coerceIn(12, 36)
        } else {
            20
        }

        val savedSpacing = PrefUtils.getReaderLineSpacing(this)

        readerSpacingProgress = if (savedSpacing.isFinite()) {
            ((savedSpacing - 1f) * 20f)
                .roundToInt()
                .coerceIn(0, 20)
        } else {
            4
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O &&
            readerAlignment == "justify"
        ) {
            readerAlignment = "right"
        }

        applyReaderSettings()
    }

    private fun applyReaderSettings() {
        val backgroundColor: Int
        val textColor: Int

        when (readerTheme) {
            "sepia" -> {
                backgroundColor = Color.parseColor("#F3EAD5")
                textColor = Color.parseColor("#3E2723")
            }

            "night" -> {
                backgroundColor = Color.parseColor("#1E1E1E")
                textColor = Color.parseColor("#E0E0E0")
            }

            else -> {
                backgroundColor = Color.parseColor("#FFF8F0")
                textColor = Color.parseColor("#2B2118")
            }
        }

        binding.chapterContentTxt.apply {
            setBackgroundColor(backgroundColor)
            setTextColor(textColor)

            setTextSize(
                TypedValue.COMPLEX_UNIT_SP,
                readerFontSize.toFloat()
            )

            setLineSpacing(
                0f,
                1f + readerSpacingProgress / 20f
            )

            textDirection = View.TEXT_DIRECTION_RTL
            textAlignment = View.TEXT_ALIGNMENT_GRAVITY

            gravity = if (readerAlignment == "center") {
                Gravity.TOP or Gravity.CENTER_HORIZONTAL
            } else {
                Gravity.TOP or Gravity.RIGHT
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                justificationMode = if (readerAlignment == "justify") {
                    Layout.JUSTIFICATION_MODE_INTER_WORD
                } else {
                    Layout.JUSTIFICATION_MODE_NONE
                }
            }
        }
    }

    private fun saveReaderSettings() {
        PrefUtils.setReaderTheme(
            this,
            readerTheme
        )

        PrefUtils.setReaderAlignment(
            this,
            readerAlignment
        )

        PrefUtils.setReaderTextSize(
            this,
            readerFontSize.toFloat()
        )

        PrefUtils.setReaderLineSpacing(
            this,
            1f + readerSpacingProgress / 20f
        )
    }


}