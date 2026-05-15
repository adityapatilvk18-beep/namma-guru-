package com.nimmaguru.app.activities

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.R
import com.nimmaguru.app.databinding.ActivitySplashBinding
import com.nimmaguru.app.utils.PrefsManager

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Animate logo
        val fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in_up)
        binding.logoContainer.startAnimation(fadeIn)

        val taglineAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in_up_delay)
        binding.tvTagline.startAnimation(taglineAnim)

        Handler(Looper.getMainLooper()).postDelayed({
            navigateNext()
        }, 2500)
    }

    private fun navigateNext() {
        val prefs = PrefsManager(this)
        when {
            !prefs.isOnboardingDone() -> {
                startActivity(Intent(this, OnboardingActivity::class.java))
            }
            !prefs.isLoggedIn() -> {
                startActivity(Intent(this, AuthActivity::class.java))
            }
            else -> {
                startActivity(Intent(this, MainActivity::class.java))
            }
        }
        finish()
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out)
    }
}
