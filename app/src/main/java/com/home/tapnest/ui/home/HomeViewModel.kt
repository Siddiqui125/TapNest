package com.home.tapnest.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.home.tapnest.domain.model.Automation
import com.home.tapnest.domain.repository.AutomationRepository
import com.home.tapnest.nfc.NfcAvailability
import com.home.tapnest.nfc.NfcReadResult
import com.home.tapnest.nfc.NfcStatus
import com.home.tapnest.nfc.NfcTagData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.home.tapnest.nfc.NfcWriteResult

data class HomeUiState(
    val nfcStatus: NfcStatus = NfcStatus(isSupported = false, isEnabled = false),
    val automations: List<Automation> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val lastScannedTag: NfcTagData? = null,
    val nfcReadError: String? = null,
    val automationIdInput: String = "",
    val pendingNfcWrite: NfcTagData? = null,
    val nfcWriteMessage: String? = null,
    val nfcWriteError: String? = null
)

class HomeViewModel(
    private val nfcAvailability: NfcAvailability,
    private val automationRepository: AutomationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refreshNfcStatus()
        observeAutomations()
    }

    fun refreshNfcStatus() {
        _uiState.update { current ->
            current.copy(nfcStatus = nfcAvailability.getStatus())
        }
    }

    private fun observeAutomations() {
        viewModelScope.launch {
            automationRepository.observeAutomations().catch { throwable ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load automations."
                    )
                }
            }.collect { automations ->
                _uiState.update {
                    it.copy(automations = automations, isLoading = false, errorMessage = null)
                }
            }
        }
    }

    class Factory(
        private val nfcAvailability: NfcAvailability,
        private val automationRepository: AutomationRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
            }
            return HomeViewModel(nfcAvailability, automationRepository) as T
        }
    }

    fun onNfcReadResult(result: NfcReadResult) {
        _uiState.update { current ->
            when (result) {
                is NfcReadResult.Success -> current.copy(
                    lastScannedTag = result.data,
                    nfcReadError = null
                )

                is NfcReadResult.Error -> current.copy(
                    nfcReadError = result.message
                )
            }
        }
    }

    fun onAutomationIdChange(value: String) {
        _uiState.update {
            it.copy(automationIdInput = value, nfcWriteError = null)
        }
    }

    fun armNfcWrite() {
        val automationId = _uiState.value.automationIdInput.trim()
        val validPattern = Regex("^[A-Za-z0-9._-]{1,128}$")

        if (!validPattern.matches(automationId)) {
            _uiState.update {
                it.copy(nfcWriteError = "Invalid automation ID")
            }
            return
        }
        _uiState.update {
            it.copy(
                pendingNfcWrite = NfcTagData(automationId),
                nfcWriteMessage = "Ready. Hold an NFC tag near your phone.",
                nfcWriteError = null,
                lastScannedTag = null,
                nfcReadError = null
            )
        }
    }

    fun cancelNfcWrite() {
        _uiState.update {
            it.copy(
                pendingNfcWrite = null,
                nfcWriteMessage = "NFC writing cancelled.",
                nfcWriteError = null
            )
        }
    }

    fun consumePendingNfcWrite(): NfcTagData? {
        while (true) {
            val current = _uiState.value
            val pending = current.pendingNfcWrite ?: return null

            val updated = current.copy(
                pendingNfcWrite = null,
                nfcWriteMessage = "Writing to NFC tag…",
                nfcWriteError = null
            )
            if (_uiState.compareAndSet(current, updated)) {
                return pending
            }
        }
    }

    fun onNfcWriteResult(result: NfcWriteResult) {
        _uiState.update { current ->
            when (result) {
                is NfcWriteResult.Success -> current.copy(
                    pendingNfcWrite = null,
                    nfcWriteMessage = "Successfully wrote automation ID: ${result.automationId}",
                    nfcWriteError = null
                )

                is NfcWriteResult.Error -> current.copy(
                    pendingNfcWrite = null,
                    nfcWriteMessage = null,
                    nfcWriteError = result.message
                )
            }
        }
    }
}