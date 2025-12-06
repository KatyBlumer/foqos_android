package dev.ambitionsoftware.foqos.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.UUID

@Entity(tableName = "blocked_profiles")
@TypeConverters(Converters::class)
data class BlockedProfile(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: String = "#007AFF", // iOS blue default
    val icon: String = "app.badge", // System icon name
    val strategy: BlockingStrategy,
    val blockedPackageNames: List<String> = emptyList(),
    val blockedDomains: List<String> = emptyList(),
    val isWhitelist: Boolean = false, // If true, block everything EXCEPT these apps
    val nfcTagId: String? = null, // NFC tag identifier
    val qrCodeData: String? = null, // QR code data
    val motivationalMessage: String? = null,
    val allowBreaks: Boolean = false,
    val breakDurationMinutes: Int = 5,
    val requirePhysicalUnblock: Boolean = true,
    val scheduleEnabled: Boolean = false,
    val scheduleDays: List<Int> = emptyList(), // 1=Sunday, 2=Monday, etc.
    val scheduleStartHour: Int = 9,
    val scheduleStartMinute: Int = 0,
    val scheduleEndHour: Int = 17,
    val scheduleEndMinute: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val isActive: Boolean = false,
    val currentSessionId: String? = null
)
