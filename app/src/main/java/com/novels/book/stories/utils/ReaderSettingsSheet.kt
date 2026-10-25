package com.novels.book.stories.utils

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.view.LayoutInflater
import android.view.View
import android.widget.SeekBar
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.novels.book.stories.R
import java.util.Locale
import kotlin.math.roundToInt

object ReaderSettingsSheet {

    fun show(
        context: Context,
        onChanged: () -> Unit = {}
    ): BottomSheetDialog {
        val dialog = BottomSheetDialog(context)

        // Allow the existing settings layout to scroll on short screens.
        val scroll = androidx.core.widget.NestedScrollView(context)

        val content = LayoutInflater.from(context).inflate(
            R.layout.item_reader_screen_bottom_sheet,
            scroll,
            false
        )

        scroll.addView(content)
        dialog.setContentView(scroll)

        var theme = PrefUtils.getReaderTheme(context)
        var alignment = PrefUtils.getReaderAlignment(context)

        val savedSize = PrefUtils.getReaderTextSize(context)
        var size = if (savedSize.isFinite()) {
            savedSize.roundToInt().coerceIn(12, 36)
        } else {
            20
        }

        val savedSpacing = PrefUtils.getReaderLineSpacing(context)
        var spacingProgress = if (savedSpacing.isFinite()) {
            ((savedSpacing - 1f) * 20f)
                .roundToInt()
                .coerceIn(0, 20)
        } else {
            4
        }

        val sizeSeek = content.findViewById<SeekBar>(
            R.id.textSizeSeekBar
        )
        val spacingSeek = content.findViewById<SeekBar>(
            R.id.lineSpacingSeekBar
        )

        val sizeLabel = content.findViewById<TextView>(
            R.id.tvTextSizeVal
        )
        val spacingLabel = content.findViewById<TextView>(
            R.id.tvLineSpacingVal
        )

        val themes = listOf(
            content.findViewById<TextView>(R.id.btnThemeDay) to "day",
            content.findViewById<TextView>(R.id.btnThemeSepia) to "sepia",
            content.findViewById<TextView>(R.id.btnThemeNight) to "night"
        )

        val alignments = listOf(
            content.findViewById<TextView>(R.id.btnAlignRight) to "right",
            content.findViewById<TextView>(R.id.btnAlignJustify) to "justify",
            content.findViewById<TextView>(R.id.btnAlignCenter) to "center"
        )

        val accent = ContextCompat.getColor(
            context,
            R.color.primary_brown
        )
        val normalText = ContextCompat.getColor(
            context,
            R.color.primary_txt
        )

        fun save() {
            PrefUtils.setReaderTheme(context, theme)
            PrefUtils.setReaderAlignment(context, alignment)
            PrefUtils.setReaderTextSize(context, size.toFloat())
            PrefUtils.setReaderLineSpacing(
                context,
                1f + spacingProgress / 20f
            )
        }

        fun updateLabels() {
            sizeLabel.text = "$size sp"

            val value = String.format(
                Locale.US,
                "%.2f",
                1f + spacingProgress / 20f
            ).trimEnd('0').trimEnd('.')

            spacingLabel.text = "${value}x"
        }

        fun updateSelections() {
            val density = context.resources.displayMetrics.density

            themes.forEach { (button, value) ->
                val selected = theme == value

                val fill = when (value) {
                    "night" -> "#1E1E1E"
                    "sepia" -> "#F3EAD5"
                    else -> "#FFF8F0"
                }

                button.isSelected = selected
                button.setTextColor(
                    Color.parseColor(
                        if (value == "night") "#E0E0E0" else "#3E2723"
                    )
                )

                button.background = GradientDrawable().apply {
                    cornerRadius = 12f * density
                    setColor(Color.parseColor(fill))
                    setStroke(
                        ((if (selected) 2f else 1f) * density)
                            .roundToInt().coerceAtLeast(1),
                        if (selected) accent
                        else Color.parseColor("#B9AA92")
                    )
                }
            }

            alignments.forEach { (button, value) ->
                val selected = alignment == value
                button.isSelected = selected

                button.setBackgroundResource(
                    if (selected) R.drawable.bg_chip_selected
                    else R.drawable.bg_chip_unselected
                )

                button.setTextColor(
                    if (selected) Color.WHITE else normalText
                )
            }
        }

        themes.forEach { (button, value) ->
            button.setOnClickListener {
                theme = value
                save()
                updateSelections()
                onChanged()
            }
        }

        alignments.forEach { (button, value) ->
            val supported =
                value != "justify" ||
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.O

            button.isEnabled = supported
            button.alpha = if (supported) 1f else 0.4f

            button.setOnClickListener {
                alignment = value
                save()
                updateSelections()
                onChanged()
            }
        }

        sizeSeek.max = 24
        sizeSeek.progress = size - 12

        spacingSeek.max = 20
        spacingSeek.progress = spacingProgress

        fun listen(
            seekBar: SeekBar,
            update: (Int) -> Unit
        ) {
            seekBar.setOnSeekBarChangeListener(
                object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(
                        seekBar: SeekBar?,
                        progress: Int,
                        fromUser: Boolean
                    ) {
                        if (!fromUser) return

                        update(progress)
                        updateLabels()
                        save()
                        onChanged()
                    }

                    override fun onStartTrackingTouch(
                        seekBar: SeekBar?
                    ) {}

                    override fun onStopTrackingTouch(
                        seekBar: SeekBar?
                    ) {}
                }
            )
        }

        listen(sizeSeek) { size = 12 + it }
        listen(spacingSeek) { spacingProgress = it }

        updateLabels()
        updateSelections()

        dialog.show()
        return dialog
    }
}