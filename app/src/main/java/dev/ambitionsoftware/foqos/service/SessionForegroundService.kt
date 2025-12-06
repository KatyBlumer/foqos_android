package dev.ambitionsoftware.foqos.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import dev.ambitionsoftware.foqos.MainActivity
import dev.ambitionsoftware.foqos.R

class SessionForegroundService : Service() {
    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "foqos_session_channel"
        const val ACTION_START_SESSION = "dev.ambitionsoftware.foqos.START_SESSION"
        const val ACTION_STOP_SESSION = "dev.ambitionsoftware.foqos.STOP_SESSION"
        const val ACTION_PAUSE_SESSION = "dev.ambitionsoftware.foqos.PAUSE_SESSION"
        const val ACTION_RESUME_SESSION = "dev.ambitionsoftware.foqos.RESUME_SESSION"
        const val EXTRA_PROFILE_NAME = "profile_name"
        const val EXTRA_SESSION_ID = "session_id"

        fun startService(context: Context, profileName: String, sessionId: String) {
            val intent = Intent(context, SessionForegroundService::class.java).apply {
                action = ACTION_START_SESSION
                putExtra(EXTRA_PROFILE_NAME, profileName)
                putExtra(EXTRA_SESSION_ID, sessionId)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stopService(context: Context) {
            val intent = Intent(context, SessionForegroundService::class.java).apply {
                action = ACTION_STOP_SESSION
            }
            context.startService(intent)
        }
    }

    private var profileName: String = ""
    private var sessionId: String = ""
    private var startTime: Long = System.currentTimeMillis()

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_SESSION -> {
                profileName = intent.getStringExtra(EXTRA_PROFILE_NAME) ?: "Focus Session"
                sessionId = intent.getStringExtra(EXTRA_SESSION_ID) ?: ""
                startTime = System.currentTimeMillis()
                startForeground(NOTIFICATION_ID, createNotification())
            }
            ACTION_STOP_SESSION -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_PAUSE_SESSION -> {
                // Update notification to show paused state
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIFICATION_ID, createNotification(isPaused = true))
            }
            ACTION_RESUME_SESSION -> {
                val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(NOTIFICATION_ID, createNotification(isPaused = false))
            }
        }
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Focus Sessions",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Notifications for active focus sessions"
                setShowBadge(false)
            }
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(isPaused: Boolean = false): Notification {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val elapsed = (System.currentTimeMillis() - startTime) / 60000
        val status = if (isPaused) "Paused" else "Active"
        val contentText = if (isPaused) {
            "Session paused • ${elapsed}min elapsed"
        } else {
            "${elapsed}min focused"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("$profileName • $status")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock) // Using system icon for now
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }
}
