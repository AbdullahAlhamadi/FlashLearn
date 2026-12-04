package com.group6.flashlearn.util

import android.graphics.Bitmap

object QrCode {
    fun generate(text: String, size: Int = 512): Bitmap {
        val qr = QrEncoder.encode(text, size)
        return Bitmap.createBitmap(qr.argb, qr.size, qr.size, Bitmap.Config.ARGB_8888)
    }
}
