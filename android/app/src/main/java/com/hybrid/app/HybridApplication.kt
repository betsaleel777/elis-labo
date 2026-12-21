package com.hybrid.app

import android.app.Application
import com.hybrid.app.database.initDatabase
import com.hybrid.app.network.initNetworkStatus
import com.hybrid.app.security.initCredentialStore
import com.hybrid.app.settings.initSettingsStore

class HybridApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initDatabase(this)
        initNetworkStatus(this)
        initCredentialStore(this)
        initSettingsStore(this)
    }
}
