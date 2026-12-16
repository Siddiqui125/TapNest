package com.home.tapnest.nfc

/** Platform-independent snapshot of NFC hardware and adapter state. */
data class NfcStatus(
    val isSupported: Boolean,
    val isEnabled: Boolean
) {
    val message: String
        get() = when {
            !isSupported -> "This device does not support NFC."
            !isEnabled -> "NFC is available but turned off."
            else -> "NFC is ready."
        }
}

/** Abstraction over Android NFC capability for testable presentation logic. */
fun interface NfcAvailability {
    fun getStatus(): NfcStatus
}
