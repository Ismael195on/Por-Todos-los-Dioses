package com.example.todoslosdioses

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.todoslosdioses.data.AndroidContextHolder
import com.example.todoslosdioses.data.initFirebase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        AndroidContextHolder.appContext = applicationContext
        initFirebase()

        setContent {
            App()
        }
    }
}
