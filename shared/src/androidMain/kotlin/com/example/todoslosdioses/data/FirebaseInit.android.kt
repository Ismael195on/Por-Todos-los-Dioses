package com.example.todoslosdioses.data

import android.content.Context
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize

object AndroidContextHolder {
    lateinit var appContext: Context
}

actual fun initFirebase() {
    val context = AndroidContextHolder.appContext
    runCatching {
        Firebase.initialize(context)
    }
}
