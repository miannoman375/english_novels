package com.novels.book.stories.activity

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.SeekBar
import androidx.cardview.widget.CardView
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ActivityReadNovelScreenBinding
import com.novels.book.stories.utils.Admobutils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
class ReadDownNovelScreen : BaseActivity() {


    protected override val enableInternetListener: Boolean = false


    lateinit var binding: ActivityReadNovelScreenBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReadNovelScreenBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ///// edge to edge
        setupEdgeToEdge(binding.root)
        binding.toolBar.backBtn.setOnClickListener { Admobutils.handleClick(this, getString(R.string.INTERSID))
        {finish() }}

        ///// banner ad
        Admobutils.BannerAd(this, getString(R.string.BANNERID))
        ///
        var file_path = intent.getStringExtra("path")
        var NovelName = intent.getStringExtra("name")

        binding.toolBar.tvToolbarTitle.text=NovelName

        loadFileContent(file_path.toString())

        binding.chapterButtonLayout.visibility= View.GONE

        binding.toolBar.settingButton.setOnClickListener { openReaderSettingsBottomSheet() }

    }




    private fun loadFileContent(filePath: String) {
        lifecycleScope.launch(Dispatchers.Main) {
            val content = readFileContent(filePath)
            // Use the content in your UI
            displayFileContent(content)
        }
    }

    private suspend fun readFileContent(filePath: String): String =
        withContext(Dispatchers.IO) {
            try {
                val file = File(filePath)
                if (file.exists()) {
                    file.readText()
                } else {
                    "File not found"
                }
            } catch (e: Exception) {
                "Error reading file: ${e.message}"
            }
        }

    private fun displayFileContent(content: String) {
        binding.chapterContentTxt.text=content
    }

    ////setting
    @SuppressLint("MissingInflatedId")
    private fun openReaderSettingsBottomSheet() {
        val bottomSheet = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.item_reader_screen_bottom_sheet, null)
        bottomSheet.setContentView(view)

        val textSizeSeek = view.findViewById<SeekBar>(R.id.textSizeSeekBar)
        val lineSpacingSeek = view.findViewById<SeekBar>(R.id.lineSpacingSeekBar)

//        val close_button = view.findViewById<CardView>(R.id.close_bottom_btn)

//        close_button.setOnClickListener { bottomSheet.dismiss() }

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