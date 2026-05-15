package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.nimmaguru.app.adapters.AppreciationAdapter
import com.nimmaguru.app.adapters.SessionAdapter
import com.nimmaguru.app.databinding.ActivityGuruDetailBinding
import com.nimmaguru.app.models.Guru
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import kotlinx.coroutines.launch

class GuruDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuruDetailBinding
    private lateinit var guru: Guru
    private val repo = FirestoreRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuruDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        guru = intent.getParcelableExtra("guru")!!

        setupToolbar()
        populateGuruInfo()
        loadSessions()
        loadAppreciations()
        setupButtons()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
        binding.collapsingToolbar.title = guru.name
    }

    private fun populateGuruInfo() {
        binding.tvName.text = guru.name
        binding.tvNameKannada.text = guru.nameKannada
        binding.tvProfession.text = guru.profession
        binding.tvVillage.text = "📍 ${guru.village}, ${guru.street}"
        binding.tvBio.text = guru.bio
        binding.tvExperience.text = "${guru.yearsOfExperience} years experience"
        binding.ratingBar.rating = guru.rating
        binding.tvRating.text = String.format("%.1f (%d reviews)", guru.rating, guru.reviewCount)
        binding.tvThankYouCount.text = "🙏 ${guru.thankYouCount} Thank You notes"

        if (guru.isVerified) {
            binding.tvVerified.visibility = View.VISIBLE
        }

        // Load photo
        if (guru.photoUrl.isNotEmpty()) {
            Glide.with(this).load(guru.photoUrl)
                .placeholder(com.nimmaguru.app.R.drawable.ic_guru_placeholder)
                .into(binding.ivGuruPhoto)
        }

        // Skills chips
        guru.skills.forEach { skill ->
            val chip = Chip(this).apply {
                text = skill
                isClickable = false
            }
            binding.chipGroupSkills.addView(chip)
        }

        // Free hours
        if (guru.freeHours.isNotEmpty()) {
            binding.tvFreeHours.text = guru.freeHours.joinToString("\n") { "• $it" }
        }

        // Languages
        binding.tvLanguages.text = "🗣️ " + guru.languages.joinToString(", ")
    }

    private fun loadSessions() {
        lifecycleScope.launch {
            when (val result = repo.getSessionsByGuru(guru.id)) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        binding.tvNoSessions.visibility = View.VISIBLE
                        binding.rvSessions.visibility = View.GONE
                    } else {
                        binding.tvNoSessions.visibility = View.GONE
                        binding.rvSessions.visibility = View.VISIBLE
                        binding.rvSessions.adapter = SessionAdapter(result.data)
                    }
                }
                else -> {}
            }
        }
    }

    private fun loadAppreciations() {
        lifecycleScope.launch {
            when (val result = repo.getAppreciationsForGuru(guru.id)) {
                is Result.Success -> {
                    if (result.data.isEmpty()) {
                        binding.tvNoAppreciations.visibility = View.VISIBLE
                    } else {
                        binding.tvNoAppreciations.visibility = View.GONE
                        binding.rvAppreciations.adapter = AppreciationAdapter(result.data)
                    }
                }
                else -> {}
            }
        }
    }

    private fun setupButtons() {
        binding.fabThankYou.setOnClickListener {
            startActivity(Intent(this, AppreciationActivity::class.java).apply {
                putExtra("guruId", guru.id)
                putExtra("guruName", guru.name)
            })
        }
    }
}
