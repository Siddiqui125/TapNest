package com.home.tapnest

import android.nfc.NfcAdapter
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.home.tapnest.data.repository.InMemoryAutomationRepository
import com.home.tapnest.nfc.AndroidNfcAvailability
import com.home.tapnest.nfc.NfcReaderController
import com.home.tapnest.ui.home.HomeScreen
import com.home.tapnest.ui.home.HomeViewModel
import com.home.tapnest.ui.theme.TapNestTheme

class MainActivity : ComponentActivity() {
    private val nfcReaderController by lazy {
        NfcReaderController(
            NfcAdapter.getDefaultAdapter(applicationContext)
        )
    }

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModel.Factory(
            nfcAvailability = AndroidNfcAvailability(applicationContext),
            automationRepository = InMemoryAutomationRepository()
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle()

            TapNestTheme {
                HomeScreen(
                    state = uiState.value,
                    onRefreshNfc = viewModel::refreshNfcStatus,
                    onAutomationIdChange = viewModel::onAutomationIdChange,
                    onArmNfcWrite = viewModel::armNfcWrite,
                    onCancelNfcWrite = viewModel::cancelNfcWrite
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshNfcStatus()

        val status = AndroidNfcAvailability(applicationContext).getStatus()
        if (status.isSupported && status.isEnabled) {
            nfcReaderController.enableReaderMode(this) { result ->
                viewModel.onNfcReadResult(result)
            }
        }
    }

    override fun onPause() {
        nfcReaderController.disableReaderMode(this)
        super.onPause()
    }
}
