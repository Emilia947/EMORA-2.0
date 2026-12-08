package com.example.emora

import android.app.Application
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings

class EmoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firestore Android SDK stores a local disk cache and queues writes
        // while offline, then synchronizes them when connectivity returns.
        FirebaseFirestore.getInstance().firestoreSettings =
            FirebaseFirestoreSettings.Builder()
                .setPersistenceEnabled(true)
                .build()
    }
}
