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

    val options = FirebaseOptions(
        applicationId = "1:69292862889:android:0893e4da05aab512ec68b8",
        apiKey = "AIzaSyCvYEDUdNSMMUPo9Hysjvbae5dUoTBOj20",
        projectId = "aaaahh-7a45d",
        storageBucket = "aaaahh-7a45d.firebasestorage.app"
    )

    Firebase.initialize(Application(), options)
    initialized = true
}
