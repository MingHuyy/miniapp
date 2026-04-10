package com.buivan.bai05_firebase

import android.app.Application
import android.util.Log
import com.buivan.bai05_firebase.util.FirebaseRuntime
import com.google.firebase.FirebaseApp

class MovieTicketApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        val app = FirebaseApp.initializeApp(this)
        FirebaseRuntime.isInitialized = app != null

        if (!FirebaseRuntime.isInitialized) {
            Log.e(TAG, FirebaseRuntime.NOT_CONFIGURED_MESSAGE)
        }
    }

    companion object {
        private const val TAG = "MovieTicketApplication"
    }
}
