package com.telegramvault.ui.screens.onboarding

import android.os.Bundle
import android.view.*
import androidx.fragment.app.Fragment
import com.telegramvault.databinding.FragmentOnboardingPageBinding

class OnboardingPageFragment : Fragment() {

    private var _binding: FragmentOnboardingPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentOnboardingPageBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        arguments?.let { args ->
            binding.ivIcon.setImageResource(args.getInt("iconRes"))
            binding.ivIcon.setColorFilter(
                requireContext().getColor(com.telegramvault.R.color.accent_cyan)
            )
            binding.tvTitle.setText(args.getInt("titleRes"))
            binding.tvDescription.setText(args.getInt("descRes"))
        }

        // Entrance animation
        binding.ivIcon.alpha       = 0f
        binding.tvTitle.alpha      = 0f
        binding.tvDescription.alpha = 0f

        binding.ivIcon.animate().alpha(1f).setDuration(400).setStartDelay(100).start()
        binding.tvTitle.animate().alpha(1f).translationY(0f).setDuration(400).setStartDelay(200).start()
        binding.tvDescription.animate().alpha(1f).setDuration(400).setStartDelay(300).start()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
