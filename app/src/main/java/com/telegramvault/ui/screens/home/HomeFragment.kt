package com.telegramvault.ui.screens.home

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
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.telegramvault.R
import com.telegramvault.data.model.TelegramAccount
import com.telegramvault.data.model.UiState
import com.telegramvault.databinding.FragmentHomeBinding
import com.telegramvault.ui.components.AccountsAdapter
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private val viewModel: HomeViewModel by viewModels()
    private lateinit var adapter: AccountsAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecycler()
        setupActions()
        observeState()
        observeEvents()

        // Delayed FAB entrance
        binding.fabAddAccount.hide()
        binding.root.postDelayed({ binding.fabAddAccount.show() }, 300)
    }

    private fun setupRecycler() {
        adapter = AccountsAdapter(
            onItemClick   = { acc -> viewModel.onAccountClicked(acc) },
            onDeleteClick = { acc -> confirmDelete(acc) }
        )
        binding.rvAccounts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = this@HomeFragment.adapter
        }
    }

    private fun setupActions() {
        binding.fabAddAccount.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_addAccount)
        }
        binding.btnSettings.setOnClickListener {
            findNavController().navigate(R.id.action_home_to_settings)
        }
    }

    private fun observeState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    val isLoading = state is UiState.Loading
                    val accounts  = if (state is UiState.Success) state.data else emptyList()
                    val isEmpty   = state is UiState.Empty

                    binding.progressBar.isVisible = isLoading
                    binding.rvAccounts.isVisible  = accounts.isNotEmpty()
                    binding.emptyState.isVisible  = isEmpty

                    if (isEmpty) {
                        binding.emptyState.startAnimation(
                            AnimationUtils.loadAnimation(requireContext(), R.anim.slide_in_up)
                        )
                    }
                    adapter.submitList(accounts)
                }
            }
        }
    }

    private fun observeEvents() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.event.collect { event ->
                    when (event) {
                        is HomeEvent.OpenProfile -> {
                            val bundle = Bundle().apply { putLong("accountId", event.account.id) }
                            findNavController().navigate(R.id.action_home_to_profile, bundle)
                        }
                        is HomeEvent.AccountDeleted -> { /* snackbar handled */ }
                        is HomeEvent.Error -> { /* log */ }
                    }
                }
            }
        }
    }

    private fun confirmDelete(account: TelegramAccount) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(getString(R.string.delete_account_title))
            .setMessage(getString(R.string.delete_account_message, account.displayName))
            .setPositiveButton(getString(R.string.delete)) { _, _ ->
                viewModel.onDeleteAccount(account)
            }
            .setNegativeButton(getString(R.string.cancel), null)
            .show()
    }

    override fun onDestroyView() { super.onDestroyView(); _binding = null }
}
