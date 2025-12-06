package dev.ambitionsoftware.foqos.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedProfileDao {
    @Query("SELECT * FROM blocked_profiles ORDER BY createdAt DESC")
    fun getAllProfiles(): Flow<List<BlockedProfile>>

    @Query("SELECT * FROM blocked_profiles WHERE id = :profileId")
    suspend fun getProfileById(profileId: String): BlockedProfile?

    @Query("SELECT * FROM blocked_profiles WHERE id = :profileId")
    fun getProfileByIdFlow(profileId: String): Flow<BlockedProfile?>

    @Query("SELECT * FROM blocked_profiles WHERE isActive = 1 LIMIT 1")
    suspend fun getActiveProfile(): BlockedProfile?

    @Query("SELECT * FROM blocked_profiles WHERE isActive = 1 LIMIT 1")
    fun getActiveProfileFlow(): Flow<BlockedProfile?>

    @Query("SELECT * FROM blocked_profiles WHERE nfcTagId = :tagId LIMIT 1")
    suspend fun getProfileByNfcTag(tagId: String): BlockedProfile?

    @Query("SELECT * FROM blocked_profiles WHERE qrCodeData = :qrData LIMIT 1")
    suspend fun getProfileByQrCode(qrData: String): BlockedProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: BlockedProfile)

    @Update
    suspend fun updateProfile(profile: BlockedProfile)

    @Delete
    suspend fun deleteProfile(profile: BlockedProfile)

    @Query("DELETE FROM blocked_profiles WHERE id = :profileId")
    suspend fun deleteProfileById(profileId: String)

    @Query("UPDATE blocked_profiles SET isActive = 0")
    suspend fun deactivateAllProfiles()

    @Query("UPDATE blocked_profiles SET isActive = 1, currentSessionId = :sessionId WHERE id = :profileId")
    suspend fun activateProfile(profileId: String, sessionId: String)

    @Query("UPDATE blocked_profiles SET isActive = 0, currentSessionId = NULL WHERE id = :profileId")
    suspend fun deactivateProfile(profileId: String)
}
