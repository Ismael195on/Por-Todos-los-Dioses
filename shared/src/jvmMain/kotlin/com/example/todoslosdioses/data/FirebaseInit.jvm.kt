package com.example.todoslosdioses.data

import android.app.Application
import com.google.firebase.FirebasePlatform
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.initialize

private var initialized = false

actual fun initFirebase() {
    if (initialized) return

    FirebasePlatform.initializeFirebasePlatform(object : FirebasePlatform() {
        private val storage = mutableMapOf<String, String>()

        override fun clear(key: String) {
            storage.remove(key)
        }

        override fun log(msg: String) {
            println("[Firebase] $msg")
        }

        override fun retrieve(key: String): String? = storage[key]

        override fun store(key: String, value: String) {
            storage[key] = value
        }
    })

    val props = java.util.Properties().apply {
        val f = java.io.File("firebase.properties")
        if (f.exists()) f.inputStream().use { load(it) }
    }

    val options = FirebaseOptions(
        applicationId = props.getProperty("applicationId") ?: System.getenv("FIREBASE_APP_ID"),
        apiKey = props.getProperty("apiKey") ?: System.getenv("FIREBASE_API_KEY"),
        projectId = props.getProperty("projectId") ?: System.getenv("FIREBASE_PROJECT_ID"),
        storageBucket = props.getProperty("storageBucket") ?: System.getenv("FIREBASE_STORAGE_BUCKET")
    )

    Firebase.initialize(Application(), options)
    initialized = true
}
