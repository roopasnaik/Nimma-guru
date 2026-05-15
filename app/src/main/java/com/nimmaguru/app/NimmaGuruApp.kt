package com.nimmaguru.app

import android.app.Application
import com.google.firebase.FirebaseApp

/**
 * Ensures Firebase is initialized once at process start.
 * (The Google Services plugin also initializes Firebase from `google-services.json`.)
 */
class NimmaGuruApp : Application() {

    override fun onCreate() {
        super.onCreate()
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this)
        }
    }
}
