package com.telegramvault.ui.screens.onboarding

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.tabs.TabLayoutMediator
import com.telegramvault.R
import com.telegramvault.data.local.prefs.AppPreferences
import com.telegramvault.databinding.FragmentOnboardingBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class OnboardingFragment : Fragment() {

    @Inject lateinit var prefs: AppPreferences
    private var _binding: FragmentOnboardingBinding? = null
    private val binding get() = _binding!!

    private val pages = listOf(
        OnboardingPage(R.drawable.ic_vault_logo, R.string.onboarding_title_1, R.string.onboarding_desc_1),
        OnboardingPage(R.drawable.ic_shield_check, R.string.onboarding_title_2, R.string.onboarding_desc_2),
        OnboardingPage(R.drawable.ic_api_key, R.string.onboarding_title_3, R.string.onboarding_desc_3)
    )

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentOnboardingBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = OnboardingPagerAdapter(this, pages)
        binding.viewPager.adapter = adapter

        TabLayoutMediator(binding.tabIndicator, binding.viewPager) { _, _ -> }.attach()

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                val isLast = position == pages.size - 1
                binding.btnGetStarted.text = if (isLast)
                    getString(R.string.get_started)
                else
                    getString(R.string.next)
            }
        })

        binding.btnGetStarted.setOnClickListener { handleNext() }
        binding.tvSkip.setOnClickListener { finish() }
    }

    private fun handleNext() {
        val current = binding.viewPager.currentItem
        if (current < pages.size - 1) {
            binding.viewPager.setCurrentItem(current + 1, true)
        } else {
            finish()
        }
    }

    private fun finish() {
        lifecycleScope.launch {
            prefs.setFirstLaunch(false)
        }
        findNavController().navigate(R.id.action_onboarding_to_home)
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}

data class OnboardingPage(val iconRes: Int, val titleRes: Int, val descRes: Int)
