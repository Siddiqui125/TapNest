package com.home.tapnest.nfc

import android.app.Activity
import android.nfc.NdefMessage
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.Ndef

sealed interface NfcReadResult {
    data class Success(val data: NfcTagData) : NfcReadResult
    data class Error(val message: String) : NfcReadResult
}

sealed interface NfcWriteResult {
    data class Success(val automationId: String) : NfcWriteResult
    data class Error(val message: String) : NfcWriteResult
}

class NfcReaderController(
    private val adapter: NfcAdapter?
) {

    fun enableReaderMode(
        activity: Activity,
        onResult: (NfcReadResult) -> Unit
    ) {
        if (adapter == null) {
            onResult(
                NfcReadResult.Error("NFC is not available on this device.")
            )
            return
        }

        if (!adapter.isEnabled) {
            onResult(
                NfcReadResult.Error("NFC is not enabled.")
            )
            return
        }

        val flags =
            NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V

        val readerCallback = NfcAdapter.ReaderCallback { tag: Tag ->
            readTag(tag, onResult)
        }

        adapter.enableReaderMode(
            activity,
            readerCallback,
            flags,
            null
        )
    }

    fun disableReaderMode(activity: Activity) {
        adapter?.disableReaderMode(activity)
    }

    private fun readTag(
        tag: Tag,
        onResult: (NfcReadResult) -> Unit
    ) {
        val ndef = Ndef.get(tag)

        if (ndef == null) {
            onResult(
                NfcReadResult.Error("Tag does not support NDEF.")
            )
            return
        }

        try {
            ndef.connect()

            val message: NdefMessage? = ndef.ndefMessage

            if (message == null) {
                onResult(
                    NfcReadResult.Error("This NFC tag is empty.")
                )
                return
            }

            val tagData = NdefTagCodec.parseMessage(message)

            if (tagData == null) {
                onResult(
                    NfcReadResult.Error(
                        "This tag does not contain TapNest data."
                    )
                )
            } else {
                onResult(NfcReadResult.Success(tagData))
            }

        } catch (exception: Exception) {
            onResult(
                NfcReadResult.Error(
                    exception.message ?: "Unable to read NFC tag."
                )
            )
        } finally {
            try {
                ndef.close()
            } catch (_: Exception) {
                // Ignore close errors.
            }
        }
    }

    fun writeTag(
        tag: Tag,
        data: NfcTagData,
        onResult: (NfcWriteResult) -> Unit
    ) {
        val ndef = Ndef.get(tag)
        if (ndef == null) {
            onResult(
                NfcWriteResult.Error("Tag does not support NDEF.")
            )
            return
        }
        try {
            ndef.connect()
            if (!ndef.isWritable) {
                onResult(
                    NfcWriteResult.Error("Tag is not writable.")
                )
                return
            }
            val message = NdefTagCodec.createMessage(data)
            val messageSize = message.toByteArray().size
            if (messageSize > ndef.maxSize) {
                onResult(
                    NfcWriteResult.Error(
                        "Tag is too small to write this data."
                    )
                )
                return
            }
            ndef.writeNdefMessage(message)
            onResult(NfcWriteResult.Success(data.automationId))
        } catch (exception: Exception) {
            onResult(
                NfcWriteResult.Error(
                    exception.message ?: "Unable to write to NFC tag."
                )
            )
        } finally {
            try {
                ndef.close()
            } catch (_: Exception) {
                
            }
        }
    }
}
