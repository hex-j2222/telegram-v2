package com.telegramvault.ui.screens.settings

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.telegramvault.databinding.FragmentThemeBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class ThemeFragment : Fragment() {

    private var _binding: FragmentThemeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: SettingsViewModel by viewModels()

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentThemeBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { findNavController().navigateUp() }

        // Observe current theme to show checkmark on the correct card
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.settings.collect { s ->
                    val isDark   = s.theme == "dark"
                    val isLight  = s.theme == "light"
                    val isSystem = s.theme == "system"

                    binding.checkDark.visibility  = if (isDark)   View.VISIBLE else View.GONE
                    binding.checkLight.visibility  = if (isLight)  View.VISIBLE else View.GONE
                    binding.checkSystem.visibility = if (isSystem) View.VISIBLE else View.GONE

                    val accentDark   = if (isDark)   0xFF00E5FF.toInt() else 0xFF1A2D4A.toInt()
                    val accentLight  = if (isLight)  0xFF00E5FF.toInt() else 0xFF1A2D4A.toInt()
                    val accentSystem = if (isSystem) 0xFF00E5FF.toInt() else 0xFF1A2D4A.toInt()

                    binding.btnDark.strokeColor   = accentDark
                    binding.btnLight.strokeColor  = accentLight
                    binding.btnSystem.strokeColor = accentSystem
                }
            }
        }

        binding.btnDark.setOnClickListener   { viewModel.setTheme("dark")   }
        binding.btnLight.setOnClickListener  { viewModel.setTheme("light")  }
        binding.btnSystem.setOnClickListener { viewModel.setTheme("system") }
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
