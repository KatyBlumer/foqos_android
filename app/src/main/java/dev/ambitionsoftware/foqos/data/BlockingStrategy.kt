package dev.ambitionsoftware.foqos.data

enum class BlockingStrategy {
    NFC,           // Start and stop by scanning the same NFC tag
    QR_CODE,       // Start and stop by scanning the same QR code
    MANUAL,        // Start and stop manually from the app
    NFC_MANUAL,    // Start manually, stop with NFC tag
    QR_MANUAL;     // Start manually, stop with QR code

    fun requiresPhysicalToStart(): Boolean {
        return this == NFC || this == QR_CODE
    }

    fun requiresPhysicalToStop(): Boolean {
        return this == NFC || this == QR_CODE || this == NFC_MANUAL || this == QR_MANUAL
    }

    fun requiresNFC(): Boolean {
        return this == NFC || this == NFC_MANUAL
    }

    fun requiresQR(): Boolean {
        return this == QR_CODE || this == QR_MANUAL
    }
}
