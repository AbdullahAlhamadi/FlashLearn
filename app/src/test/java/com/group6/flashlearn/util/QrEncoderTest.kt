package com.group6.flashlearn.util

import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.WriterException
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.data.DeckText
import org.junit.Assert.assertEquals
import org.junit.Test

class QrEncoderTest {

    private fun decode(qr: QrPixels): String {
        val source = RGBLuminanceSource(qr.size, qr.size, qr.argb)
        val hints = mapOf(DecodeHintType.PURE_BARCODE to true)
        return QRCodeReader().decode(BinaryBitmap(HybridBinarizer(source)), hints).text
    }

    @Test
    fun exportedDeck_survivesEncodeAndScan() {
        val text = DeckText.format(Deck(1, "Biology", "", 0), listOf(Card(10, 1, "Powerhouse?", "Mitochondria")))

        assertEquals(text, decode(QrEncoder.encode(text, 512)))
    }

    @Test
    fun arabicText_survivesEncodeAndScan() {
        val text = DeckText.format(Deck(1, "جغرافيا", "", 0), listOf(Card(10, 1, "ما هي عاصمة السعودية؟", "الرياض")))

        assertEquals(text, decode(QrEncoder.encode(text, 512)))
    }

    @Test
    fun outputIsSquareAndMatchesRequestedSize() {
        val qr = QrEncoder.encode("hello", 512)

        assertEquals(512, qr.size)
        assertEquals(512 * 512, qr.argb.size)
    }

    @Test(expected = WriterException::class)
    fun deckTooLargeForOneCode_throws() {
        QrEncoder.encode("x".repeat(5_000), 512)
    }
}
