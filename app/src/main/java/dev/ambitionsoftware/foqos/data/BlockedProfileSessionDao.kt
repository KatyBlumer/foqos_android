package dev.ambitionsoftware.foqos.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedProfileSessionDao {
    @Query("SELECT * FROM blocked_profile_sessions ORDER BY startTime DESC")
    fun getAllSessions(): Flow<List<BlockedProfileSession>>

    @Query("SELECT * FROM blocked_profile_sessions WHERE profileId = :profileId ORDER BY startTime DESC")
    fun getSessionsForProfile(profileId: String): Flow<List<BlockedProfileSession>>

    @Query("SELECT * FROM blocked_profile_sessions WHERE id = :sessionId")
    suspend fun getSessionById(sessionId: String): BlockedProfileSession?

    @Query("SELECT * FROM blocked_profile_sessions WHERE id = :sessionId")
    fun getSessionByIdFlow(sessionId: String): Flow<BlockedProfileSession?>

    @Query("SELECT * FROM blocked_profile_sessions WHERE profileId = :profileId AND endTime IS NULL LIMIT 1")
    suspend fun getActiveSession(profileId: String): BlockedProfileSession?

    @Query("SELECT * FROM blocked_profile_sessions WHERE profileId = :profileId AND endTime IS NULL LIMIT 1")
    fun getActiveSessionFlow(profileId: String): Flow<BlockedProfileSession?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: BlockedProfileSession)

    @Update
    suspend fun updateSession(session: BlockedProfileSession)

    @Delete
    suspend fun deleteSession(session: BlockedProfileSession)

    @Query("DELETE FROM blocked_profile_sessions WHERE profileId = :profileId")
    suspend fun deleteSessionsForProfile(profileId: String)

    @Query("SELECT * FROM blocked_profile_sessions WHERE startTime >= :startTime AND startTime <= :endTime ORDER BY startTime DESC")
    fun getSessionsInRange(startTime: Long, endTime: Long): Flow<List<BlockedProfileSession>>

    @Query("SELECT COUNT(*) FROM blocked_profile_sessions WHERE profileId = :profileId AND endTime IS NOT NULL")
    suspend fun getCompletedSessionCount(profileId: String): Int

    @Query("SELECT SUM((CASE WHEN endTime IS NULL THEN :currentTime ELSE endTime END) - startTime) FROM blocked_profile_sessions WHERE profileId = :profileId")
    suspend fun getTotalFocusTimeMillis(profileId: String, currentTime: Long = System.currentTimeMillis()): Long?
}
