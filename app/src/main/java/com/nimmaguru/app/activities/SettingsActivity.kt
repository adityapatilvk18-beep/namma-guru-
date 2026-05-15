package com.nimmaguru.app.activities

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.databinding.ActivitySettingsBinding
import com.nimmaguru.app.utils.PrefsManager
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = PrefsManager(this)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // Set current language selection
        val currentLang = prefs.getLanguage()
        binding.rgLanguage.check(
            if (currentLang == "kn") binding.rbKannada.id else binding.rbEnglish.id
        )

        // Text size
        binding.sliderTextSize.value = prefs.getTextSize()

        binding.btnSaveSettings.setOnClickListener {
            val lang = if (binding.rbKannada.isChecked) "kn" else "en"
            prefs.setLanguage(lang)
            prefs.setTextSize(binding.sliderTextSize.value)

            // Apply locale
            val locale = Locale(lang)
            Locale.setDefault(locale)
            val config = resources.configuration
            config.setLocale(locale)
            resources.updateConfiguration(config, resources.displayMetrics)

            Toast.makeText(this, "Settings saved. Restart app to apply language.", Toast.LENGTH_LONG).show()
            finish()
        }

        // Notifications toggle
        binding.switchNotifications.isChecked = prefs.areNotificationsEnabled()
        binding.switchNotifications.setOnCheckedChangeListener { _, isChecked ->
            prefs.setNotificationsEnabled(isChecked)
        }
    }
}
