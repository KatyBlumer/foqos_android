package dev.ambitionsoftware.foqos

import android.app.Application
import dev.ambitionsoftware.foqos.data.FoqosDatabase

class FoqosApplication : Application() {
    val database: FoqosDatabase by lazy {
        FoqosDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
