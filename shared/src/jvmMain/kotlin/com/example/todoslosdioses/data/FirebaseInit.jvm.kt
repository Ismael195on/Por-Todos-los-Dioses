package com.example.todoslosdioses.data

import android.app.Application
import com.example.todoslosdioses.registrarLog
import com.google.firebase.FirebasePlatform
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.initialize
import java.io.File
import java.util.Properties

private var initialized = false

private fun loadFirebaseProps(): Properties {
    val props = Properties()
    var dir: File? = File("").absoluteFile
    var encontrado = false
    while (dir != null && !encontrado) {
        val f = File(dir, "firebase.properties")
        if (f.exists()) {
            f.inputStream().use { props.load(it) }
            encontrado = true
        } else {
            dir = dir.parentFile
        }
    }
    return props
}

private fun Properties.require(key: String, envName: String): String =
    getProperty(key)?.takeIf { it.isNotBlank() }
        ?: System.getenv(envName)?.takeIf { it.isNotBlank() }
        ?: error("Falta '$key' en firebase.properties o la variable de entorno $envName")

actual fun initFirebase() {
    if (initialized) return

    FirebasePlatform.initializeFirebasePlatform(object : FirebasePlatform() {
        private val storage = mutableMapOf<String, String>()

        override fun clear(key: String) {
            storage.remove(key)
        }

        override fun log(msg: String) {
            registrarLog("Firebase", msg)
        }

        override fun retrieve(key: String): String? = storage[key]

        override fun store(key: String, value: String) {
            storage[key] = value
        }
    })

    val props = loadFirebaseProps()

    val options = FirebaseOptions(
        applicationId = props.require("applicationId", "FIREBASE_APP_ID"),
        apiKey = props.require("apiKey", "FIREBASE_API_KEY"),
        projectId = props.require("projectId", "FIREBASE_PROJECT_ID"),
        storageBucket = props.require("storageBucket", "FIREBASE_STORAGE_BUCKET")
    )

    Firebase.initialize(Application(), options)
    initialized = true
}