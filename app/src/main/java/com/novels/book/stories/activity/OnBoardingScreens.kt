package com.novels.book.stories.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentStatePagerAdapter
import androidx.viewpager.widget.PagerAdapter
import androidx.viewpager.widget.ViewPager
import com.novels.book.stories.R
import com.novels.book.stories.databinding.ActivityOnBoardingScreensBinding
import com.novels.book.stories.fragment.OnBoardFragment
import com.novels.book.stories.utils.PrefUtils
import java.lang.reflect.Method

class OnBoardingScreens : BaseActivity() {
    lateinit var binding: ActivityOnBoardingScreensBinding

    private lateinit var pagerAdapter: PagerAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnBoardingScreensBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)

        binding.vpScreen.offscreenPageLimit = 1

        pagerAdapter = ScreenSlidePagerAdapter(supportFragmentManager)
        binding.vpScreen.adapter = pagerAdapter
        binding.dotsIndicator.setViewPager(binding.vpScreen)

        binding.btnNext.setOnClickListener {
            if (binding.vpScreen.currentItem < 2) {
                binding.vpScreen.setCurrentItem(
                    binding.vpScreen.currentItem + 1,
                    true
                )
            } else {
                openHome()
            }
        }

        binding.vpScreen.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
            override fun onPageScrolled(
                position: Int,
                positionOffset: Float,
                positionOffsetPixels: Int
            ) {
                // no-op
            }

            override fun onPageSelected(position: Int) {
                updateControls(position)
            }

            override fun onPageScrollStateChanged(state: Int) {
                // no-op
            }
        })

        binding.vpScreen.post {
            updateControls(binding.vpScreen.currentItem)
        }
    }

    private fun updateControls(position: Int) {
        val isLastPage = position == 2

        binding.btnSkip.visibility =
            if (isLastPage) View.INVISIBLE else View.VISIBLE

        binding.btnNext.visibility = View.VISIBLE
        binding.dotsIndicator.visibility = View.VISIBLE

        binding.tvNext.text =
            if (isLastPage) "Get Started" else "Next"
    }

    private inner class ScreenSlidePagerAdapter(
        fm: FragmentManager
    ) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getItem(position: Int): Fragment {
            return OnBoardFragment.newInstance(position)
        }

        override fun getCount(): Int = 3
    }

    private fun openHome() {
        PrefUtils.setFirstTimeFalse(this)

        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        )

        finish()
    }
}
