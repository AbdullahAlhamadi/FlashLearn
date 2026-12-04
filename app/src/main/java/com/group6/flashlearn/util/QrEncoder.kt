package com.group6.flashlearn.util

import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/** A square QR image as ARGB pixels, row by row. */
class QrPixels(val size: Int, val argb: IntArray)

object QrEncoder {
    private const val BLACK = 0xFF000000.toInt()
    private const val WHITE = 0xFFFFFFFF.toInt()

    /**
     * Encodes [text] as UTF-8 (zxing's default is ISO-8859-1, which turns
     * Arabic and other non-Latin text into "?"). Throws
     * com.google.zxing.WriterException if the text is too long for one QR code.
     */
    fun encode(text: String, size: Int): QrPixels {
        val hints = mapOf(EncodeHintType.CHARACTER_SET to "UTF-8", EncodeHintType.MARGIN to 1)
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, hints)
        val side = matrix.width
        return QrPixels(side, IntArray(side * side) { i -> if (matrix.get(i % side, i / side)) BLACK else WHITE })
    }
}
