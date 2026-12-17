package com.example.todoslosdioses.auth

import java.io.File
import java.util.Properties

actual object FirebaseConfig {
    private val props: Properties by lazy {
        val p = Properties()
        var dir: File? = File("").absoluteFile
        var encontrado = false
        while (dir != null && !encontrado) {
            val f = File(dir, "firebase.properties")
            if (f.exists()) {
                f.inputStream().use { p.load(it) }
                encontrado = true
            } else {
                dir = dir.parentFile
            }
        }
        p
    }

    private fun read(key: String, envName: String): String =
        props.getProperty(key)?.takeIf { it.isNotBlank() }
            ?: System.getenv(envName)?.takeIf { it.isNotBlank() }
            ?: ""

    actual val apiKey: String = read("apiKey", "FIREBASE_API_KEY")
    actual val projectId: String = read("projectId", "FIREBASE_PROJECT_ID")
}
