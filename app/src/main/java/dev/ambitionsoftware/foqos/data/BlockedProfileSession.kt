package dev.ambitionsoftware.foqos.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import java.util.UUID

@Entity(tableName = "blocked_profile_sessions")
@TypeConverters(Converters::class)
data class BlockedProfileSession(
    @PrimaryKey
    val id: String = UUID.randomUUID().toString(),
    val profileId: String,
    val startTime: Long,
    val endTime: Long? = null,
    val breaks: List<BreakPeriod> = emptyList(),
    val wasEmergencyStop: Boolean = false,
    val scheduledSession: Boolean = false
) {
    fun getDurationMinutes(): Int {
        val end = endTime ?: System.currentTimeMillis()
        return ((end - startTime) / 60000).toInt()
    }

    fun getTotalBreakMinutes(): Int {
        return breaks.sumOf { it.getDurationMinutes() }
    }

    fun getActiveFocusMinutes(): Int {
        return getDurationMinutes() - getTotalBreakMinutes()
    }
}

data class BreakPeriod(
    val startTime: Long,
    val endTime: Long? = null
) {
    fun getDurationMinutes(): Int {
        val end = endTime ?: System.currentTimeMillis()
        return ((end - startTime) / 60000).toInt()
    }
}
