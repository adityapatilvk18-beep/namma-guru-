package com.nimmaguru.app.fragments

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.nimmaguru.app.activities.AuthActivity
import com.nimmaguru.app.activities.GuruProfileActivity
import com.nimmaguru.app.activities.SettingsActivity
import com.nimmaguru.app.databinding.FragmentProfileBinding
import com.nimmaguru.app.utils.PrefsManager

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private lateinit var prefs: PrefsManager

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        prefs = PrefsManager(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.tvName.text = prefs.getUserName().ifEmpty { "Guest User" }
        binding.tvEmail.text = "Role: ${prefs.getUserType().capitalize()}"

        binding.btnEditGuruProfile.visibility = if (prefs.getUserType() == "guru") View.VISIBLE else View.GONE

        binding.btnEditGuruProfile.setOnClickListener {
            startActivity(Intent(requireContext(), GuruProfileActivity::class.java))
        }
        binding.btnSettings.setOnClickListener {
            startActivity(Intent(requireContext(), SettingsActivity::class.java))
        }
        binding.btnSignOut.setOnClickListener {
            prefs.clear()
            startActivity(Intent(requireContext(), AuthActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
