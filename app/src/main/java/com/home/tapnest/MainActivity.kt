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
import com.home.tapnest.nfc.NfcReadResult
import com.home.tapnest.nfc.NfcReaderController
import com.home.tapnest.ui.home.HomeScreen
import com.home.tapnest.ui.home.HomeViewModel
import com.home.tapnest.ui.theme.TapNestTheme
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import com.home.tapnest.googlehome.GoogleHomeClientProvider

class MainActivity : ComponentActivity() {

    private val nfcReaderController by lazy {
        NfcReaderController(
            NfcAdapter.getDefaultAdapter(applicationContext)
        )
    }

    private val nfcExecutor = Executors.newSingleThreadExecutor()

    private val nfcOperationInProgress = AtomicBoolean(false)

    private val viewModel: HomeViewModel by viewModels {
        HomeViewModel.Factory(
            nfcAvailability = AndroidNfcAvailability(applicationContext),
            automationRepository = InMemoryAutomationRepository(),
            homeClient = GoogleHomeClientProvider.get(applicationContext)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val homeClient = GoogleHomeClientProvider.get(applicationContext)
        homeClient.registerActivityResultCallerForPermissions(this)

        setContent {
            val uiState = viewModel.uiState.collectAsStateWithLifecycle()

            TapNestTheme {
                HomeScreen(
                    state = uiState.value,
                    onRefreshNfc = viewModel::refreshNfcStatus,
                    onAutomationIdChange = viewModel::onAutomationIdChange,
                    onArmNfcWrite = viewModel::armNfcWrite,
                    onCancelNfcWrite = viewModel::cancelNfcWrite,
                    onConnectGoogleHome = viewModel::connectGoogleHome
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshNfcStatus()

        val status = AndroidNfcAvailability(applicationContext).getStatus()

        if (status.isSupported && status.isEnabled) {
            nfcReaderController.enableReaderMode(
                activity = this,

                onTagDiscovered = { tag ->
                    if (nfcOperationInProgress.compareAndSet(false, true)) {

                        // Capture the user's intent at the moment the tag is discovered.
                        val pendingWrite = viewModel.consumePendingNfcWrite()

                        nfcExecutor.execute {
                            try {
                                if (pendingWrite != null) {
                                    nfcReaderController.writeTag(
                                        tag,
                                        pendingWrite,
                                        viewModel::onNfcWriteResult
                                    )
                                } else {
                                    nfcReaderController.readTag(
                                        tag,
                                        viewModel::onNfcReadResult
                                    )
                                }
                            } finally {
                                nfcOperationInProgress.set(false)
                            }
                        }
                    }
                },

                onError = { message ->
                    viewModel.onNfcReadResult(
                        NfcReadResult.Error(message)
                    )
                }
            )
        }
    }

    override fun onPause() {
        nfcReaderController.disableReaderMode(this)
        super.onPause()
    }

    override fun onDestroy() {
        nfcExecutor.shutdown()
        super.onDestroy()
    }
}
