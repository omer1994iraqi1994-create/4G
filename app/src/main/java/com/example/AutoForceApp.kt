package com.example

import android.app.Application
import com.example.data.prefs.SettingsStore
import com.example.platform.RealTelephonyMonitor

class AutoForceApp : Application() {

    lateinit var settingsStore: SettingsStore
        private set

    lateinit var telephonyMonitor: RealTelephonyMonitor
        private set

    override fun onCreate() {
        super.onCreate()
        settingsStore = SettingsStore(this)
        telephonyMonitor = RealTelephonyMonitor(this)
    }
}
