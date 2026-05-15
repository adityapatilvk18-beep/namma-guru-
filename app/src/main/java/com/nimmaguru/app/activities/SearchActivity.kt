package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.android.material.chip.Chip
import com.nimmaguru.app.adapters.GuruListAdapter
import com.nimmaguru.app.databinding.ActivitySearchBinding
import com.nimmaguru.app.models.Guru
import com.nimmaguru.app.models.SkillRepository
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SearchActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySearchBinding
    private val repo = FirestoreRepository()
    private var allGurus = listOf<Guru>()
    private var selectedSkill: String? = null
    private var searchJob: Job? = null
    private lateinit var adapter: GuruListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupChips()
        setupRecyclerView()
        setupSearch()
        loadAllGurus()

        // Handle pre-selected skill from HomeFragment
        intent.getStringExtra("skill")?.let { skill ->
            selectedSkill = skill
            filterBySkill(skill)
        }
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupChips() {
        SkillRepository.allSkills.forEach { skill ->
            val chip = Chip(this).apply {
                text = "${skill.icon} ${skill.name}"
                isCheckable = true
                tag = skill.name
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        selectedSkill = skill.name
                        filterGurus()
                    } else if (selectedSkill == skill.name) {
                        selectedSkill = null
                        filterGurus()
                    }
                }
            }
            binding.chipGroupSkills.addView(chip)
        }
    }

    private fun setupRecyclerView() {
        adapter = GuruListAdapter { guru ->
            startActivity(Intent(this, GuruDetailActivity::class.java).apply {
                putExtra("guru", guru)
            })
        }
        binding.rvGurus.adapter = adapter
    }

    private fun setupSearch() {
        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                searchJob?.cancel()
                searchJob = lifecycleScope.launch {
                    delay(300)
                    filterGurus()
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })
    }

    private fun loadAllGurus() {
        showLoading(true)
        lifecycleScope.launch {
            when (val result = repo.getAllGurus()) {
                is Result.Success -> {
                    allGurus = result.data
                    showLoading(false)
                    filterGurus()
                }
                is Result.Error -> {
                    showLoading(false)
                    showEmpty(true)
                }
                else -> {}
            }
        }
    }

    private fun filterBySkill(skill: String) {
        // Check the corresponding chip
        for (i in 0 until binding.chipGroupSkills.childCount) {
            val chip = binding.chipGroupSkills.getChildAt(i) as? Chip
            if (chip?.tag == skill) {
                chip.isChecked = true
                break
            }
        }
        filterGurus()
    }

    private fun filterGurus() {
        val query = binding.etSearch.text.toString().trim().lowercase()
        val filtered = allGurus.filter { guru ->
            val matchesQuery = query.isEmpty() ||
                    guru.name.lowercase().contains(query) ||
                    guru.village.lowercase().contains(query) ||
                    guru.street.lowercase().contains(query) ||
                    guru.skills.any { it.lowercase().contains(query) }

            val matchesSkill = selectedSkill == null ||
                    guru.skills.contains(selectedSkill)

            matchesQuery && matchesSkill
        }

        adapter.submitList(filtered)
        showEmpty(filtered.isEmpty() && allGurus.isNotEmpty())

        binding.tvResultCount.text = "${filtered.size} Guru${if (filtered.size != 1) "s" else ""} found"
    }

    private fun showLoading(show: Boolean) {
        binding.shimmerSearch.visibility = if (show) View.VISIBLE else View.GONE
        binding.rvGurus.visibility = if (show) View.GONE else View.VISIBLE
        if (show) binding.shimmerSearch.startShimmer() else binding.shimmerSearch.stopShimmer()
    }

    private fun showEmpty(show: Boolean) {
        binding.layoutEmpty.visibility = if (show) View.VISIBLE else View.GONE
    }
}
