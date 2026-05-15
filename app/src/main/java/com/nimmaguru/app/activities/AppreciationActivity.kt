package com.nimmaguru.app.activities

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Timestamp
import com.nimmaguru.app.databinding.ActivityAppreciationBinding
import com.nimmaguru.app.models.Appreciation
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import com.nimmaguru.app.utils.PrefsManager
import kotlinx.coroutines.launch

class AppreciationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAppreciationBinding
    private val repo = FirestoreRepository()
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAppreciationBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PrefsManager(this)

        val guruId = intent.getStringExtra("guruId") ?: ""
        val guruName = intent.getStringExtra("guruName") ?: ""

        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.tvGuruName.text = "To: $guruName"

        // Subject chips
        val subjects = listOf("Mathematics", "Science", "English", "Kannada", "Computer Basics",
            "Carpentry", "Music", "Drawing", "Yoga", "Other")
        subjects.forEach { subject ->
            val chip = com.google.android.material.chip.Chip(this).apply {
                text = subject
                isCheckable = true
            }
            binding.chipGroupSubject.addView(chip)
        }

        binding.btnPost.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()
            val messageKannada = binding.etMessageKannada.text.toString().trim()

            if (message.isEmpty()) {
                binding.etMessage.error = "Please write a message"
                return@setOnClickListener
            }

            // Get selected subject
            var selectedSubject = ""
            for (i in 0 until binding.chipGroupSubject.childCount) {
                val chip = binding.chipGroupSubject.getChildAt(i) as? com.google.android.material.chip.Chip
                if (chip?.isChecked == true) {
                    selectedSubject = chip.text.toString()
                    break
                }
            }

            val appreciation = Appreciation(
                fromStudentId = prefs.getUserId(),
                fromStudentName = prefs.getUserName().ifEmpty { "A Student" },
                fromStudentPhoto = "", // Local user doesn't have photo URL yet
                toGuruId = guruId,
                toGuruName = guruName,
                message = message,
                messageKannada = messageKannada,
                subject = selectedSubject,
                timestamp = Timestamp.now(),
                isPublic = binding.switchPublic.isChecked
            )

            binding.btnPost.isEnabled = false
            binding.progressBar.visibility = View.VISIBLE

            lifecycleScope.launch {
                when (val result = repo.postAppreciation(appreciation)) {
                    is Result.Success -> {
                        binding.progressBar.visibility = View.GONE
                        Toast.makeText(this@AppreciationActivity,
                            "🙏 Thank you note sent to $guruName!", Toast.LENGTH_LONG).show()
                        // Show success animation
                        binding.lottieSuccess.visibility = View.VISIBLE
                        binding.lottieSuccess.playAnimation()
                        binding.lottieSuccess.postDelayed({ finish() }, 2000)
                    }
                    is Result.Error -> {
                        binding.progressBar.visibility = View.GONE
                        binding.btnPost.isEnabled = true
                        Toast.makeText(this@AppreciationActivity,
                            "Failed to send: ${result.exception.message}", Toast.LENGTH_LONG).show()
                    }
                    else -> {}
                }
            }
        }
    }
}
