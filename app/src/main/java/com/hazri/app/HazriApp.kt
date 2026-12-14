package com.hazri.app

import android.app.Application
import android.content.Context
import com.hazri.app.backup.DriveBackup
import com.hazri.app.data.Prefs
import com.hazri.app.data.Store
import com.hazri.app.ui.Sounds
import com.hazri.app.ui.Voice

/** App-wide singletons. */
object Graph {
    lateinit var app: Context
        private set
    lateinit var prefs: Prefs
        private set
    lateinit var store: Store
        private set
    lateinit var sounds: Sounds
        private set
    lateinit var voice: Voice
        private set

    fun init(application: Application) {
        app = application
        prefs = Prefs(application)
        store = Store(application)
        sounds = Sounds(application)
        voice = Voice(application)
        // A few minutes after the last change, back up to Google Drive (if connected).
        store.onChange = { DriveBackup.backupSoon(application) }
        DriveBackup.schedule(application)
    }
}

class HazriApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}
