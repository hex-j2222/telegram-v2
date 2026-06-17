package com.telegramvault.ui.screens.settings

import android.os.Bundle
import android.view.*
import android.view.animation.AnimationUtils
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.telegramvault.R
import com.telegramvault.databinding.FragmentSettingsBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentSettingsBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Entrance animation
        val slideIn = AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_up)
        binding.root.startAnimation(slideIn)

        setupNav()
        observeSettings()
    }

    private fun setupNav() {
        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        binding.switchBiometric.setOnCheckedChangeListener { _, checked ->
            viewModel.setBiometric(checked)
        }
        binding.switchPin.setOnCheckedChangeListener { _, checked ->
            if (checked) findNavController().navigate(R.id.action_settings_to_setPin)
            else viewModel.disablePin()
        }
        binding.switchPattern.setOnCheckedChangeListener { _, checked ->
            if (checked) findNavController().navigate(R.id.action_settings_to_setPattern)
            else viewModel.disablePattern()
        }
        binding.switchNotifications.setOnCheckedChangeListener { _, checked ->
            viewModel.setNotifications(checked)
        }

        binding.btnLanguage.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_language)
        }
        binding.btnTheme.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_theme)
        }
        binding.btnAbout.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_about)
        }
        binding.btnGoogleDrive.setOnClickListener {
            viewModel.toggleGoogleDrive(requireActivity())
        }
    }

    private fun observeSettings() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { s ->
                    // Avoid re-triggering listeners while updating programmatically
                    binding.switchBiometric.setOnCheckedChangeListener(null)
                    binding.switchPin.setOnCheckedChangeListener(null)
                    binding.switchPattern.setOnCheckedChangeListener(null)
                    binding.switchNotifications.setOnCheckedChangeListener(null)

                    binding.switchBiometric.isChecked     = s.biometricEnabled
                    binding.switchPin.isChecked            = s.pinEnabled
                    binding.switchPattern.isChecked        = s.patternEnabled
                    binding.switchNotifications.isChecked  = s.notificationsEnabled

                    binding.tvCurrentTheme.text = when (s.theme) {
                        "light"  -> getString(R.string.light_theme)
                        "system" -> getString(R.string.system_theme)
                        else     -> getString(R.string.dark_theme)
                    }

                    binding.tvGoogleStatus.text = if (s.googleSignedIn)
                        getString(R.string.google_signed_in)
                    else
                        getString(R.string.google_not_signed_in)

                    // Re-attach listeners after state update
                    setupNav()
                }
            }
        }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
