package com.tzerone.tznotes

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings

class TZNotesApp : Application() {
    override fun onCreate() {
        super.onCreate()
        initFirebase()
    }

    private fun initFirebase() {
        if (FirebaseApp.getApps(this).isEmpty()) {
            val options = FirebaseOptions.Builder()
                .setApiKey("AIzaSyDeXocT1jmqVYAxO2IBEtfruakq0RiNQ8s")
                .setApplicationId("1:846245113181:web:79ec2e016756a77bea4cb4")
                .setProjectId("tzerone-note")
                .setStorageBucket("tzerone-note.firebasestorage.app")
                .setGcmSenderId("846245113181")
                .build()
            FirebaseApp.initializeApp(this, options)
        }
        val firestore = FirebaseFirestore.getInstance()
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(PersistentCacheSettings.newBuilder().build())
            .build()
        firestore.firestoreSettings = settings
    }
}
