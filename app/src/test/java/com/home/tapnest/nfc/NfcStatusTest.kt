package com.home.tapnest.nfc

import org.junit.Assert.assertEquals
import org.junit.Test

class NfcStatusTest {

    @Test
    fun unsupportedDeviceShowsUnsupportedMessage() {
        val status = NfcStatus(isSupported = false, isEnabled = false)

        assertEquals("This device does not support NFC.", status.message)
    }

    @Test
    fun disabledAdapterShowsEnableMessage() {
        val status = NfcStatus(isSupported = true, isEnabled = false)

        assertEquals("NFC is available but turned off.", status.message)
    }

    @Test
    fun enabledAdapterShowsReadyMessage() {
        val status = NfcStatus(isSupported = true, isEnabled = true)

        assertEquals("NFC is ready.", status.message)
    }
}
