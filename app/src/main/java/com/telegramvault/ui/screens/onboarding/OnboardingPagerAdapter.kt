package com.telegramvault.ui.screens.onboarding

import android.os.Bundle
import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

class OnboardingPagerAdapter(
    fragment: Fragment,
    private val pages: List<OnboardingPage>
) : FragmentStateAdapter(fragment) {

    override fun getItemCount() = pages.size

    override fun createFragment(position: Int): Fragment {
        val page = pages[position]
        return OnboardingPageFragment().apply {
            arguments = Bundle().apply {
                putInt("iconRes",  page.iconRes)
                putInt("titleRes", page.titleRes)
                putInt("descRes",  page.descRes)
            }
        }
    }
}
