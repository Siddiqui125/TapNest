package com.home.tapnest.nfc

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import java.nio.charset.StandardCharsets

object NdefTagCodec {
    private const val MINE_TYPE = "application/vnd.com.home.tapnest.automation"
    private val validIdPattern =
        Regex("^[A-Za-z0-9._-]{1,128}$")

    fun createMessage(data: NfcTagData): NdefMessage {
        require(validIdPattern.matches(data.automationId)) {
            "Invalid automation id: ${data.automationId}"
        }
        val record = NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            MINE_TYPE.toByteArray(StandardCharsets.US_ASCII),
            ByteArray(0),
            data.automationId.toByteArray(StandardCharsets.UTF_8)
        )
        return NdefMessage(
            arrayOf(record)
        )
    }

    fun parseMessage(message: NdefMessage): NfcTagData? {
        val record = message.records.firstOrNull() {
            it.tnf == NdefRecord.TNF_MIME_MEDIA &&
                    it.type.toString(StandardCharsets.US_ASCII) == MINE_TYPE
        } ?: return null
        val automationId = record.payload.toString(StandardCharsets.UTF_8)

        if (!validIdPattern.matches(automationId)) {
            return null
        }
        return NfcTagData(automationId)
    }
}
