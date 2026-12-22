package com.example.todoslosdioses.auth

import com.example.todoslosdioses.data.AndroidContextHolder
import java.util.Properties

actual object FirebaseConfig {
    private val props: Properties by lazy {
        val p = Properties()
        runCatching {
            AndroidContextHolder.appContext.assets.open("firebase.properties").use { p.load(it) }
        }
        p
    }

    private fun read(key: String): String =
        props.getProperty(key)?.takeIf { it.isNotBlank() } ?: ""

    actual val apiKey: String = read("apiKey")
    actual val projectId: String = read("projectId")
}
