package com.telegramvault.ui.screens.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.telegramvault.R
import com.telegramvault.data.local.prefs.AppPreferences
import com.telegramvault.security.CryptoManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SetPinPhase { ENTER, CONFIRM }

data class SetPinState(
    val enteredLength: Int  = 0,
    val phase: SetPinPhase  = SetPinPhase.ENTER,
    val error: String       = "",
    val done: Boolean       = false
) {
    val isConfirming get() = phase == SetPinPhase.CONFIRM
}

@HiltViewModel
class SetPinViewModel @Inject constructor(
    private val prefs: AppPreferences,
    private val crypto: CryptoManager
) : ViewModel() {

    private val _state = MutableStateFlow(SetPinState())
    val state: StateFlow<SetPinState> = _state.asStateFlow()

    private val firstPin   = StringBuilder()
    private val confirmPin = StringBuilder()

    fun onDigit(digit: String) {
        val current = if (_state.value.isConfirming) confirmPin else firstPin
        if (current.length >= 6) return
        current.append(digit)
        _state.update { it.copy(enteredLength = current.length, error = "") }
        if (current.length == 6) onPinComplete()
    }

    fun onDelete() {
        val current = if (_state.value.isConfirming) confirmPin else firstPin
        if (current.isEmpty()) return
        current.deleteCharAt(current.length - 1)
        _state.update { it.copy(enteredLength = current.length) }
    }

    private fun onPinComplete() {
        if (!_state.value.isConfirming) {
            // Move to confirm phase
            _state.update { it.copy(phase = SetPinPhase.CONFIRM, enteredLength = 0) }
        } else {
            // FIX: compare strings, not StringBuilder references
            if (firstPin.toString() == confirmPin.toString()) {
                viewModelScope.launch {
                    val hash = crypto.hashPassword(firstPin.toString())
                    prefs.setPinHash(hash)
                    prefs.setPinEnabled(true)
                    prefs.setLockEnabled(true)
                    _state.update { it.copy(done = true) }
                }
            } else {
                // Clear both and restart
                firstPin.clear()
                confirmPin.clear()
                _state.value = SetPinState(error = "رمزا PIN لا يتطابقان، حاول مجدداً")
            }
        }
    }
}
