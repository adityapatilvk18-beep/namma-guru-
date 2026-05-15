package com.nimmaguru.app.activities

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.google.firebase.storage.FirebaseStorage
import com.nimmaguru.app.databinding.ActivityGuruProfileBinding
import com.nimmaguru.app.models.Guru
import com.nimmaguru.app.models.SkillRepository
import com.nimmaguru.app.repository.FirestoreRepository
import com.nimmaguru.app.repository.Result
import com.nimmaguru.app.utils.PrefsManager
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class GuruProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGuruProfileBinding
    private val repo = FirestoreRepository()
    private lateinit var prefs: PrefsManager
    private var selectedPhotoUri: Uri? = null
    private val selectedSkills = mutableSetOf<String>()
    private var existingGuru: Guru? = null

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            selectedPhotoUri = it
            binding.ivProfilePhoto.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGuruProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        prefs = PrefsManager(this)

        setupToolbar()
        setupSkillChips()
        setupFreeHoursAdder()
        loadExistingProfile()
        setupSaveButton()

        binding.ivProfilePhoto.setOnClickListener {
            pickImageLauncher.launch("image/*")
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
        title = "My Guru Profile"
    }

    private fun setupSkillChips() {
        SkillRepository.allSkills.forEach { skill ->
            val chip = Chip(this).apply {
                text = "${skill.icon} ${skill.name}"
                isCheckable = true
                tag = skill.name
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) selectedSkills.add(skill.name) else selectedSkills.remove(skill.name)
                }
            }
            binding.chipGroupSkills.addView(chip)
        }
    }

    private fun setupFreeHoursAdder() {
        binding.btnAddHour.setOnClickListener {
            val day = binding.spinnerDay.selectedItem.toString()
            val timeFrom = binding.etTimeFrom.text.toString().trim()
            val timeTo = binding.etTimeTo.text.toString().trim()
            if (timeFrom.isNotEmpty() && timeTo.isNotEmpty()) {
                addHourChip("$day $timeFrom-$timeTo")
                binding.etTimeFrom.text?.clear()
                binding.etTimeTo.text?.clear()
            }
        }
    }

    private fun addHourChip(hour: String) {
        val chip = Chip(this).apply {
            text = hour
            isCloseIconVisible = true
            setOnCloseIconClickListener { binding.chipGroupHours.removeView(this) }
        }
        binding.chipGroupHours.addView(chip)
    }

    private fun loadExistingProfile() {
        val uid = prefs.getUserId()
        lifecycleScope.launch {
            val gurus = (repo.getAllGurus() as? Result.Success)?.data
            existingGuru = gurus?.find { it.userId == uid }
            existingGuru?.let { guru ->
                binding.etName.setText(guru.name)
                binding.etNameKannada.setText(guru.nameKannada)
                binding.etBio.setText(guru.bio)
                binding.etBioKannada.setText(guru.bioKannada)
                binding.etVillage.setText(guru.village)
                binding.etStreet.setText(guru.street)
                binding.etProfession.setText(guru.profession)
                binding.etExperience.setText(guru.yearsOfExperience.toString())
                binding.etPhone.setText(guru.phone)

                for (i in 0 until binding.chipGroupSkills.childCount) {
                    val chip = binding.chipGroupSkills.getChildAt(i) as? Chip
                    if (guru.skills.contains(chip?.tag)) {
                        chip?.isChecked = true
                        chip?.tag?.let { selectedSkills.add(it.toString()) }
                    }
                }

                guru.freeHours.forEach { addHourChip(it) }

                if (guru.photoUrl.isNotEmpty()) {
                    Glide.with(this@GuruProfileActivity).load(guru.photoUrl).into(binding.ivProfilePhoto)
                }
            }
        }
    }

    private fun setupSaveButton() {
        binding.btnSave.setOnClickListener {
            validateAndSave()
        }
    }

    private fun validateAndSave() {
        val name = binding.etName.text.toString().trim()
        val village = binding.etVillage.text.toString().trim()

        if (name.isEmpty()) {
            binding.etName.error = "Name is required"
            return
        }
        if (selectedSkills.isEmpty()) {
            Toast.makeText(this, "Please select at least one skill", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnSave.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            var photoUrl = existingGuru?.photoUrl ?: ""

            selectedPhotoUri?.let { uri ->
                try {
                    val storageRef = FirebaseStorage.getInstance().reference
                        .child("guru_photos/${prefs.getUserId()}.jpg")
                    storageRef.putFile(uri).await()
                    photoUrl = storageRef.downloadUrl.await().toString()
                } catch (e: Exception) {
                    Toast.makeText(this@GuruProfileActivity, "Photo upload failed: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }

            val freeHours = mutableListOf<String>()
            for (i in 0 until binding.chipGroupHours.childCount) {
                val chip = binding.chipGroupHours.getChildAt(i) as? Chip
                chip?.text?.toString()?.let { freeHours.add(it) }
            }

            val guru = Guru(
                id = existingGuru?.id ?: "",
                userId = prefs.getUserId(),
                name = name,
                nameKannada = binding.etNameKannada.text.toString().trim(),
                bio = binding.etBio.text.toString().trim(),
                bioKannada = binding.etBioKannada.text.toString().trim(),
                village = village,
                street = binding.etStreet.text.toString().trim(),
                profession = binding.etProfession.text.toString().trim(),
                yearsOfExperience = binding.etExperience.text.toString().toIntOrNull() ?: 0,
                phone = binding.etPhone.text.toString().trim(),
                skills = selectedSkills.toList(),
                freeHours = freeHours,
                photoUrl = photoUrl,
                rating = existingGuru?.rating ?: 0f,
                reviewCount = existingGuru?.reviewCount ?: 0,
                thankYouCount = existingGuru?.thankYouCount ?: 0
            )

            when (val result = repo.saveGuru(guru)) {
                is Result.Success -> {
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(this@GuruProfileActivity, "Profile saved successfully! 🙏", Toast.LENGTH_LONG).show()
                    finish()
                }
                is Result.Error -> {
                    binding.progressBar.visibility = View.GONE
                    binding.btnSave.isEnabled = true
                    Toast.makeText(this@GuruProfileActivity, "Save failed: ${result.exception.message}", Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }
}
