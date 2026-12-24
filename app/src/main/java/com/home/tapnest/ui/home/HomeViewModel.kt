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
import com.google.home.HomeClient
import com.google.home.PermissionsState
import com.google.home.PermissionsResultStatus
import com.google.home.ForcePermissionFlow

data class GoogleHomeDeviceUi(
    val id: String,
    val name: String,
    val roomName: String?,
    val isMatterDevice: Boolean
)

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
    val nfcWriteError: String? = null,
    val googleHomeStatus: String = "Checking Google Home connection…",
    val isRequestingGoogleHomePermissions: Boolean = false,
    val googleHomeError: String? = null,
    val googleHomeStructureName: String? = null,
    val googleHomeDevices: List<GoogleHomeDeviceUI> = emptyList(),
    val isLoadingGoogleHomeDevices: Boolean = false,
    val googleHomeDeviceError: String? = null
)

class HomeViewModel(
    private val nfcAvailability: NfcAvailability,
    private val automationRepository: AutomationRepository,
    private val homeClient: HomeClient
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        refreshNfcStatus()
        observeAutomations()
        observeGoogleHomePermissions()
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
        private val automationRepository: AutomationRepository,
        private val homeClient: HomeClient
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (!modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                throw IllegalArgumentException(
                    "Unknown ViewModel class: ${modelClass.name}"
                )
            }

            return HomeViewModel(
                nfcAvailability = nfcAvailability,
                automationRepository = automationRepository,
                homeClient = homeClient
            ) as T
        }
    }

    fun onNfcReadResult(result: NfcReadResult) {
        _uiState.update { current ->
            when (result) {
                is NfcReadResult.Success -> current.copy(
                    lastScannedTag = result.data, nfcReadError = null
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
                    pendingNfcWrite = null, nfcWriteMessage = null, nfcWriteError = result.message
                )
            }
        }
    }

    fun observeGoogleHomePermissions() {
        viewModelScope.launch {
            homeClient.hasPermissions().catch { error ->
                _uiState.update {
                    it.copy(
                        googleHomeStatus = "Unable to check Google Home permissions.",
                        googleHomeError = error.message
                            ?: "Unable to check Google Home permissions."
                    )
                }
            }.collect { permissionsState ->
                _uiState.update { current ->
                    current.copy(
                        googleHomeStatus = when (permissionsState) {
                            PermissionsState.GRANTED -> {
                                loadGoogleHomeDevices()
                                "Google Home Connected "
                            }

                            PermissionsState.NOT_GRANTED -> "Google Home Not Connected yet"
                            PermissionsState.PERMISSIONS_STATE_UNAVAILABLE -> "Google Home permission Status not available"
                            PermissionsState.PERMISSIONS_STATE_UNINITIALIZED -> "Google Home permission Status not initialized"
                            else -> "Unknown Google Home permission Status"
                        }, googleHomeError = null
                    )
                }
            }
        }
    }

    fun connectGoogleHome() {
        if (_uiState.value.isRequestingGoogleHomePermissions) return
        viewModelScope.launch {
            _uiState.update {
                it.copy(isRequestingGoogleHomePermissions = true, googleHomeError = null)
            }
            try {
                val result = homeClient.requestPermissions(
                    forcePermissionFlow = ForcePermissionFlow.DO_NOT_FORCE_LAUNCH
                )
                when (result.status) {
                    PermissionsResultStatus.SUCCESS -> {
                        _uiState.update {
                            it.copy(
                                isRequestingGoogleHomePermissions = false,
                                googleHomeStatus = "Google Home Connected",
                                googleHomeError = null
                            )
                        }
                    }

                    PermissionsResultStatus.CANCELLED -> {
                        _uiState.update {
                            it.copy(
                                isRequestingGoogleHomePermissions = false,
                                googleHomeStatus = "Google Home Connection Cancelled",
                                googleHomeError = null
                            )
                        }
                    }

                    PermissionsResultStatus.ERROR -> {
                        _uiState.update {
                            it.copy(
                                isRequestingGoogleHomePermissions = false,
                                googleHomeStatus = "Google Home Connection Error",
                                googleHomeError = result.errorMessage
                            )
                        }
                    }
                }
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isRequestingGoogleHomePermissions = false,
                        googleHomeStatus = "Google Home Connection Error",
                        googleHomeError = error.message ?: "An unexpected error occurred."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isRequestingGoogleHomePermissions = false)
                }
            }
        }
    }

    fun loadGoogleHomeDevices() {
        if (_uiState.value.isLoadingGoogleHomeDevices) return

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingGoogleHomeDevices = true,
                    googleHomeDeviceError = null
                )
            }

            try {
                val structures = homeClient.structures().list()

                val structure = structures.firstOrNull()

                if (structure == null) {
                    _uiState.update {
                        it.copy(
                            googleHomeStructureName = null,
                            googleHomeDevices = emptyList(),
                            googleHomeDeviceError =
                                "No Google Home structure is available."
                        )
                    }
                    return@launch
                }

                val rooms = structure.rooms().list()

                val roomNames = rooms.associate {
                    it.id.id to it.name
                }

                val devices = structure.devices().list().map { device ->
                    GoogleHomeDeviceUi(
                        id = device.id.id,
                        name = device.name,
                        roomName = device.roomId?.id?.let {
                            roomNames[it]
                        },
                        isMatterDevice = device.isMatterDevice
                    )
                }

                _uiState.update {
                    it.copy(
                        googleHomeStructureName = structure.name,
                        googleHomeDevices = devices,
                        googleHomeDeviceError = null
                    )
                }

            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        googleHomeDeviceError =
                            error.message ?: "Unable to load Google Home devices."
                    )
                }
            } finally {
                _uiState.update {
                    it.copy(isLoadingGoogleHomeDevices = false)
                }
            }
        }
    }

}