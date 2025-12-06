package dev.ambitionsoftware.foqos.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import androidx.core.content.ContextCompat
import dev.ambitionsoftware.foqos.data.FoqosDatabase
import dev.ambitionsoftware.foqos.util.SessionManager
import kotlinx.coroutines.*

class AppBlockingAccessibilityService : AccessibilityService() {
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var sessionManager: SessionManager
    private var lastBlockedPackage: String? = null
    private var lastBlockTime: Long = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        val database = FoqosDatabase.getDatabase(applicationContext)
        sessionManager = SessionManager.getInstance(applicationContext, database)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) {
            return
        }

        val packageName = event.packageName?.toString() ?: return

        // Don't block our own app or system apps
        if (packageName == this.packageName ||
            packageName.startsWith("com.android.") ||
            packageName.startsWith("com.google.android."))
        {
            return
        }

        // Throttle checks to avoid excessive blocking
        val currentTime = System.currentTimeMillis()
        if (packageName == lastBlockedPackage && currentTime - lastBlockTime < 1000) {
            return
        }

        serviceScope.launch {
            if (sessionManager.shouldBlockApp(packageName)) {
                lastBlockedPackage = packageName
                lastBlockTime = currentTime
                blockApp(packageName)
            }
        }
    }

    private fun blockApp(packageName: String) {
        // Go to home screen
        val homeIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_HOME)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(homeIntent)

        // Could also show a blocking screen activity here
        // showBlockingScreen(packageName)
    }

    private fun showBlockingScreen(packageName: String) {
        val blockIntent = Intent(this, dev.ambitionsoftware.foqos.ui.BlockedAppActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("blocked_package", packageName)
        }
        startActivity(blockIntent)
    }

    override fun onInterrupt() {
        // Called when the service is interrupted
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }
}
