package dev.ambitionsoftware.foqos.util

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

object QRCodeManager {
    fun generateQRCode(profileId: String, size: Int = 512): Bitmap? {
        return try {
            val deepLink = "foqos://profile/$profileId"
            val hints = hashMapOf<EncodeHintType, Any>()
            hints[EncodeHintType.MARGIN] = 1

            val qrCodeWriter = QRCodeWriter()
            val bitMatrix = qrCodeWriter.encode(deepLink, BarcodeFormat.QR_CODE, size, size, hints)

            val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.RGB_565)
            for (x in 0 until size) {
                for (y in 0 until size) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun parseQRCode(data: String): String? {
        // Expected format: foqos://profile/{profileId}
        return when {
            data.startsWith("foqos://profile/") -> {
                data.substringAfter("foqos://profile/")
            }
            data.startsWith("https://foqos.app/profile/") -> {
                data.substringAfter("https://foqos.app/profile/")
            }
            else -> null
        }
    }
}
