package com.nimmaguru.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.nimmaguru.app.activities.GuruDetailActivity
import com.nimmaguru.app.activities.SearchActivity
import com.nimmaguru.app.activities.WallOfFameActivity
import com.nimmaguru.app.adapters.FeaturedGuruAdapter
import com.nimmaguru.app.adapters.SkillChipAdapter
import com.nimmaguru.app.databinding.FragmentHomeBinding
import com.nimmaguru.app.models.SkillRepository
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import com.nimmaguru.app.utils.PrefsManager
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val repo = FirestoreRepository()
    private lateinit var prefs: PrefsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        prefs = PrefsManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupGreeting()
        setupSkillChips()
        loadFeaturedGurus()
        setupClickListeners()
    }

    private fun setupGreeting() {
        val name = prefs.getUserName().ifEmpty { "Friend" }
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour < 12 -> "Good Morning"
            hour < 17 -> "Good Afternoon"
            else -> "Good Evening"
        }
        binding.tvGreeting.text = "$greeting, $name 👋"
    }

    private fun setupSkillChips() {
        val skills = SkillRepository.allSkills.take(8)
        val adapter = SkillChipAdapter(skills) { skill ->
            startActivity(Intent(requireContext(), SearchActivity::class.java).apply {
                putExtra("skill", skill.name)
            })
        }
        binding.rvSkillChips.adapter = adapter
    }

    private fun loadFeaturedGurus() {
        binding.shimmerFeatured.startShimmer()
        binding.rvFeaturedGurus.visibility = View.GONE

        lifecycleScope.launch {
            when (val result = repo.getFeaturedGurus()) {
                is Result.Success -> {
                    binding.shimmerFeatured.stopShimmer()
                    binding.shimmerFeatured.visibility = View.GONE
                    binding.rvFeaturedGurus.visibility = View.VISIBLE

                    val adapter = FeaturedGuruAdapter(result.data) { guru ->
                        startActivity(Intent(requireContext(), GuruDetailActivity::class.java).apply {
                            putExtra("guru", guru)
                        })
                    }
                    binding.rvFeaturedGurus.adapter = adapter
                }
                is Result.Error -> {
                    binding.shimmerFeatured.stopShimmer()
                    binding.shimmerFeatured.visibility = View.GONE
                    // Show empty state
                }
                else -> {}
            }
        }
    }

    private fun setupClickListeners() {
        binding.cardSearch.setOnClickListener {
            startActivity(Intent(requireContext(), SearchActivity::class.java))
        }
        binding.btnViewWallOfFame.setOnClickListener {
            startActivity(Intent(requireContext(), WallOfFameActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
