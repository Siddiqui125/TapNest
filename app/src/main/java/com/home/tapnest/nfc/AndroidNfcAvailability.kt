package com.home.tapnest.nfc

import android.content.Context
import android.nfc.NfcAdapter

/**
 * Reads NFC capability from the current Android device.
 * Tag discovery and foreground reader mode will be implemented in Phase 2.
 */
class AndroidNfcAvailability(context: Context) : NfcAvailability {
    private val appContext = context.applicationContext

    override fun getStatus(): NfcStatus {
        val adapter = NfcAdapter.getDefaultAdapter(appContext)
        return NfcStatus(
            isSupported = adapter != null,
            isEnabled = adapter?.isEnabled == true
        )
    }
}
