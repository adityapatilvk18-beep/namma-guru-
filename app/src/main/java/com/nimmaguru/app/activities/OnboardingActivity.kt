package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.nimmaguru.app.adapters.OnboardingAdapter
import com.nimmaguru.app.databinding.ActivityOnboardingBinding
import com.nimmaguru.app.models.OnboardingPage
import com.nimmaguru.app.utils.PrefsManager

class OnboardingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityOnboardingBinding
    private lateinit var adapter: OnboardingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val pages = listOf(
            OnboardingPage(
                title = "Nimma Guru",
                titleKannada = "ನಿಮ್ಮ ಗುರು",
                description = "Connect with retired professionals in your village who want to share their knowledge for free.",
                descriptionKannada = "ನಿಮ್ಮ ಗ್ರಾಮದ ನಿವೃತ್ತ ತಜ್ಞರೊಂದಿಗೆ ಸಂಪರ್ಕ ಸಾಧಿಸಿ.",
                lottieFile = "onboarding_1.json",
                backgroundColor = "#FFF8E7"
            ),
            OnboardingPage(
                title = "Find Your Mentor",
                titleKannada = "ನಿಮ್ಮ ಗುರುಗಳನ್ನು ಹುಡುಕಿ",
                description = "Search for Gurus by subject, village or street. Filter by Math, Science, Carpentry and more.",
                descriptionKannada = "ವಿಷಯ, ಗ್ರಾಮ ಅಥವಾ ಬೀದಿಯ ಮೂಲಕ ಗುರುಗಳನ್ನು ಹುಡುಕಿ.",
                lottieFile = "onboarding_2.json",
                backgroundColor = "#E8F5E9"
            ),
            OnboardingPage(
                title = "Class Calendar",
                titleKannada = "ತರಗತಿ ಕ್ಯಾಲೆಂಡರ್",
                description = "View upcoming sessions at your local Samudaya Bhavana and never miss a class.",
                descriptionKannada = "ನಿಮ್ಮ ಸ್ಥಳೀಯ ಸಮುದಾಯ ಭವನದ ತರಗತಿಗಳನ್ನು ನೋಡಿ.",
                lottieFile = "onboarding_3.json",
                backgroundColor = "#E3F2FD"
            ),
            OnboardingPage(
                title = "Say Thank You",
                titleKannada = "ಧನ್ಯವಾದ ಹೇಳಿ",
                description = "Post Thank You notes to your Guru and help build a culture of Gyaan-Daan.",
                descriptionKannada = "ನಿಮ್ಮ ಗುರುಗಳಿಗೆ ಧನ್ಯವಾದ ಪತ್ರ ಬರೆಯಿರಿ.",
                lottieFile = "onboarding_4.json",
                backgroundColor = "#FCE4EC"
            )
        )

        adapter = OnboardingAdapter(pages)
        binding.viewPager.adapter = adapter

        binding.dotsIndicator.attachTo(binding.viewPager)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                if (position == pages.size - 1) {
                    binding.btnNext.text = "Get Started"
                } else {
                    binding.btnNext.text = "Next"
                }
            }
        })

        binding.btnNext.setOnClickListener {
            val current = binding.viewPager.currentItem
            if (current < pages.size - 1) {
                binding.viewPager.currentItem = current + 1
            } else {
                finishOnboarding()
            }
        }

        binding.btnSkip.setOnClickListener { finishOnboarding() }
    }

    private fun finishOnboarding() {
        PrefsManager(this).setOnboardingDone()
        startActivity(Intent(this, AuthActivity::class.java))
        finish()
    }
}
