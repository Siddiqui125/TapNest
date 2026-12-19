package com.home.tapnest.nfc

import android.nfc.NdefMessage
import android.nfc.NdefRecord
import androidx.test.ext.junit.runners.AndroidJUnit4
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import java.nio.charset.StandardCharsets

@RunWith(AndroidJUnit4::class)
class NdefTagCodecTest {
    companion object {
        private const val MINE_TYPE =
            "application/vnd.com.home.tapnest.automation"
    }

    @Test
    fun createAndParseMessage_roundTripsAutomation() {
        val original = NfcTagData(automationId = "kitchen-lights-on")
        val message = NdefTagCodec.createMessage(original)
        val result = NdefTagCodec.parseMessage(message)

        assertEquals(original, result)
    }

    @Test
    fun createMessage_usesMimeMediaRecord() {
        val message = NdefTagCodec.createMessage(NfcTagData(automationId = "kitchen-lights-on"))
        val record = message.records.first()

        assertEquals(NdefRecord.TNF_MIME_MEDIA, record.tnf)
        assertEquals(MINE_TYPE, record.type.toString(StandardCharsets.US_ASCII))
    }

    @Test
    fun createMessage_rejectInvalidAutomationId() {
        val invalidIds = listOf(
            "",
            " ",
            "living Room",
            "living/room",
            "a".repeat(129)
        )
        invalidIds.forEach { invalidId ->
            assertThrows(IllegalArgumentException::class.java) {
                NdefTagCodec.createMessage(NfcTagData(automationId = invalidId))
            }
        }
    }

    @Test
    fun parseMessage_returnsNullForUnrelatedMimeType() {
        val record = NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            "application/vnd.example.other".toByteArray(
                StandardCharsets.US_ASCII
            ),
            ByteArray(0),
            "some-data".toByteArray(StandardCharsets.UTF_8)
        )
        val result = NdefTagCodec.parseMessage(
            NdefMessage(
                arrayOf(record)
            )
        )
        assertNull(result)
    }

    @Test
    fun parseMessage_returnsNullForInvalidAutomationId() {
        val record = createTapNestRecord("invalid automation id")
        val result = NdefTagCodec.parseMessage(
            NdefMessage(
                arrayOf(record)
            )
        )
        assertNull(result)
    }

    @Test
    fun parseMessage_returnsNullForEmptyAutomationId() {
        val record = createTapNestRecord("")
        val result = NdefTagCodec.parseMessage(
            NdefMessage(
                arrayOf(record)
            )
        )
        assertNull(result)
    }

    @Test
    fun parseMessage_findsTapNestRecordAmongOtherRecords() {
        val unrelatedRecord = NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            "application/vnd.example.other".toByteArray(
                StandardCharsets.US_ASCII
            ),
            ByteArray(0),
            "other-data".toByteArray(StandardCharsets.UTF_8)
        )
        val tapNestRecord = createTapNestRecord("kitchen-lights-on")
        val message = NdefMessage(
            arrayOf(unrelatedRecord, tapNestRecord)
        )
        assertEquals(
            NfcTagData(automationId = "kitchen-lights-on"),
            NdefTagCodec.parseMessage(message)
        )
    }

    private fun createTapNestRecord(automationId: String): NdefRecord {
        return NdefRecord(
            NdefRecord.TNF_MIME_MEDIA,
            MINE_TYPE.toByteArray(StandardCharsets.US_ASCII),
            ByteArray(0),
            automationId.toByteArray(StandardCharsets.UTF_8)
        )
    }
}
