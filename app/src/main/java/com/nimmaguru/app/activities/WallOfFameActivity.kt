package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.nimmaguru.app.adapters.WallOfFameAdapter
import com.nimmaguru.app.databinding.ActivityWallOfFameBinding
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import kotlinx.coroutines.launch

class WallOfFameActivity : AppCompatActivity() {

    private lateinit var binding: ActivityWallOfFameBinding
    private val repo = FirestoreRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWallOfFameBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        loadTopGurus()
    }

    private fun loadTopGurus() {
        binding.shimmerWallOfFame.startShimmer()
        lifecycleScope.launch {
            when (val result = repo.getTopGurusForWallOfFame()) {
                is Result.Success -> {
                    binding.shimmerWallOfFame.stopShimmer()
                    binding.shimmerWallOfFame.visibility = View.GONE
                    binding.rvWallOfFame.visibility = View.VISIBLE

                    val adapter = WallOfFameAdapter(result.data) { guru ->
                        startActivity(Intent(this@WallOfFameActivity, GuruDetailActivity::class.java).apply {
                            putExtra("guru", guru)
                        })
                    }
                    binding.rvWallOfFame.adapter = adapter
                }
                is Result.Error -> {
                    binding.shimmerWallOfFame.stopShimmer()
                    binding.shimmerWallOfFame.visibility = View.GONE
                    binding.tvError.visibility = View.VISIBLE
                    binding.tvError.text = "Could not load Wall of Fame. Please try again."
                }
                else -> {}
            }
        }
    }
}
