package com.novels.book.stories.activity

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
import java.lang.reflect.Method

class OnBoardingScreens : BaseActivity() {
    lateinit var binding: ActivityOnBoardingScreensBinding

    private lateinit var pagerAdapter: PagerAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnBoardingScreensBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)

        pagerAdapter = ScreenSlidePagerAdapter(supportFragmentManager)
        binding.vpScreen.adapter = pagerAdapter
        binding.dotsIndicator.setViewPager(binding.vpScreen)

        binding.btnNext.setOnClickListener {
            binding.vpScreen.currentItem = binding.vpScreen.currentItem + 1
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
                if (position == 2) {
                    binding.btnNext.visibility = View.INVISIBLE
                    binding.dotsIndicator.visibility = View.INVISIBLE
                } else {
                    binding.btnNext.visibility = View.VISIBLE
                    binding.dotsIndicator.visibility = View.VISIBLE
                }
            }

            override fun onPageScrollStateChanged(state: Int) {
                // no-op
            }
        })
    }

    private inner class ScreenSlidePagerAdapter(
        fm: FragmentManager
    ) : FragmentStatePagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getItem(position: Int): Fragment {
            return OnBoardFragment.newInstance(position)
        }

        override fun getCount(): Int = 3
    }
}
