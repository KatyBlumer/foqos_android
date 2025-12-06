package dev.ambitionsoftware.foqos.util

import android.content.Context
import dev.ambitionsoftware.foqos.data.*
import dev.ambitionsoftware.foqos.service.SessionForegroundService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.util.UUID

class SessionManager private constructor(
    private val context: Context,
    private val database: FoqosDatabase
) {
    private val profileDao = database.blockedProfileDao()
    private val sessionDao = database.blockedProfileSessionDao()

    companion object {
        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context, database: FoqosDatabase): SessionManager {
            return INSTANCE ?: synchronized(this) {
                val instance = SessionManager(context.applicationContext, database)
                INSTANCE = instance
                instance
            }
        }
    }

    suspend fun startSession(profileId: String): Result<String> {
        return try {
            val profile = profileDao.getProfileById(profileId)
                ?: return Result.failure(Exception("Profile not found"))

            // Deactivate any existing sessions
            profileDao.deactivateAllProfiles()

            // Create new session
            val sessionId = UUID.randomUUID().toString()
            val session = BlockedProfileSession(
                id = sessionId,
                profileId = profileId,
                startTime = System.currentTimeMillis()
            )
            sessionDao.insertSession(session)

            // Activate profile
            profileDao.activateProfile(profileId, sessionId)

            // Start foreground service
            SessionForegroundService.startService(context, profile.name, sessionId)

            Result.success(sessionId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun stopSession(profileId: String, isEmergency: Boolean = false): Result<Unit> {
        return try {
            val profile = profileDao.getProfileById(profileId)
                ?: return Result.failure(Exception("Profile not found"))

            val session = profile.currentSessionId?.let { sessionDao.getSessionById(it) }
                ?: return Result.failure(Exception("No active session"))

            // End session
            val updatedSession = session.copy(
                endTime = System.currentTimeMillis(),
                wasEmergencyStop = isEmergency
            )
            sessionDao.updateSession(updatedSession)

            // Deactivate profile
            profileDao.deactivateProfile(profileId)

            // Stop foreground service
            SessionForegroundService.stopService(context)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun pauseSession(sessionId: String): Result<Unit> {
        return try {
            val session = sessionDao.getSessionById(sessionId)
                ?: return Result.failure(Exception("Session not found"))

            val breaks = session.breaks.toMutableList()
            breaks.add(BreakPeriod(startTime = System.currentTimeMillis()))

            val updatedSession = session.copy(breaks = breaks)
            sessionDao.updateSession(updatedSession)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resumeSession(sessionId: String): Result<Unit> {
        return try {
            val session = sessionDao.getSessionById(sessionId)
                ?: return Result.failure(Exception("Session not found"))

            val breaks = session.breaks.toMutableList()
            if (breaks.isNotEmpty()) {
                val lastBreak = breaks.last()
                if (lastBreak.endTime == null) {
                    breaks[breaks.lastIndex] = lastBreak.copy(endTime = System.currentTimeMillis())
                }
            }

            val updatedSession = session.copy(breaks = breaks)
            sessionDao.updateSession(updatedSession)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun shouldBlockApp(packageName: String): Boolean {
        val activeProfile = profileDao.getActiveProfile() ?: return false

        // Check if currently on break
        val session = activeProfile.currentSessionId?.let { sessionDao.getSessionById(it) }
        val onBreak = session?.breaks?.lastOrNull()?.endTime == null

        if (onBreak && activeProfile.allowBreaks) {
            return false
        }

        return if (activeProfile.isWhitelist) {
            // Whitelist mode: block everything EXCEPT listed apps
            !activeProfile.blockedPackageNames.contains(packageName)
        } else {
            // Blocklist mode: block only listed apps
            activeProfile.blockedPackageNames.contains(packageName)
        }
    }

    fun getActiveProfile(): Flow<BlockedProfile?> {
        return profileDao.getActiveProfileFlow()
    }

    suspend fun getActiveSession(): BlockedProfileSession? {
        val profile = profileDao.getActiveProfile() ?: return null
        return profile.currentSessionId?.let { sessionDao.getSessionById(it) }
    }
}
