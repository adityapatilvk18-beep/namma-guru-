package com.nimmaguru.app.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.nimmaguru.app.databinding.ActivityAuthBinding
import com.nimmaguru.app.utils.PrefsManager

class AuthActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAuthBinding
    private lateinit var prefs: PrefsManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PrefsManager(this)

        setupButtons()
    }

    private fun setupButtons() {
        binding.btnAuth.setOnClickListener {
            val name = binding.etName.text.toString().trim()
            val village = binding.etVillage.text.toString().trim()

            if (name.isEmpty()) {
                binding.etName.error = "Please enter your name"
                return@setOnClickListener
            }

            val userType = if (binding.rbGuru.isChecked) "guru" else "student"
            
            // Save locally
            prefs.setLoggedIn(true)
            prefs.setUserName(name)
            prefs.setUserType(userType)
            // We could also save village in prefs if needed later
            
            if (userType == "guru") {
                startActivity(Intent(this, GuruProfileActivity::class.java).apply {
                    putExtra("isNewProfile", true)
                })
            } else {
                goToMain()
            }
            finish()
        }

        binding.btnGuest.setOnClickListener {
            prefs.setLoggedIn(true)
            prefs.setUserName("Guest")
            prefs.setUserType("student")
            goToMain()
        }
    }

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
