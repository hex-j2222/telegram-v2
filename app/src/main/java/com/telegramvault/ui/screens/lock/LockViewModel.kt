package com.telegramvault.ui.screens.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telegramvault.data.local.prefs.AppPreferences
import com.telegramvault.security.CryptoManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LockState(
    val enteredLength: Int = 0,
    val error: String = "",
    val unlocked: Boolean = false,
    val isLoading: Boolean = true   // true until hashes are loaded
)

@HiltViewModel
class LockViewModel @Inject constructor(
    private val prefs: AppPreferences,
    private val crypto: CryptoManager
) : ViewModel() {

    private val _state = MutableStateFlow(LockState())
    val state: StateFlow<LockState> = _state.asStateFlow()

    private val enteredPin = StringBuilder()

    // ── FIX: use StateFlow so hashes are ready before user taps ──
    private val pinHash: StateFlow<String> = prefs.pinHash
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    private val patternHash: StateFlow<String> = prefs.patternHash
        .stateIn(viewModelScope, SharingStarted.Eagerly, "")

    init {
        // Mark loading=false once we get the first real emission from DataStore
        viewModelScope.launch {
            combine(prefs.pinHash, prefs.patternHash) { _, _ -> Unit }
                .first()
            _state.update { it.copy(isLoading = false) }
        }
    }

    fun onDigit(digit: String) {
        if (_state.value.isLoading) return        // guard: hashes not ready yet
        if (enteredPin.length >= 6) return
        enteredPin.append(digit)
        _state.update { it.copy(enteredLength = enteredPin.length, error = "") }
        if (enteredPin.length == 6) verifyPin()
    }

    fun onDelete() {
        if (enteredPin.isEmpty()) return
        enteredPin.deleteCharAt(enteredPin.length - 1)
        _state.update { it.copy(enteredLength = enteredPin.length, error = "") }
    }

    private fun verifyPin() {
        val inputHash = crypto.hashPassword(enteredPin.toString())
        enteredPin.clear()

        val stored = pinHash.value
        if (stored.isNotEmpty() && inputHash == stored) {
            _state.update { it.copy(unlocked = true, enteredLength = 0) }
        } else {
            _state.update { it.copy(enteredLength = 0, error = "رمز PIN غير صحيح. حاول مجدداً.") }
        }
    }

    fun onBiometricSuccess() {
        _state.update { it.copy(unlocked = true) }
    }

    fun verifyPattern(pattern: String) {
        val inputHash = crypto.hashPassword(pattern)
        val stored = patternHash.value
        if (stored.isNotEmpty() && inputHash == stored) {
            _state.update { it.copy(unlocked = true) }
        } else {
            _state.update { it.copy(error = "النمط غير صحيح.") }
        }
    }
}
