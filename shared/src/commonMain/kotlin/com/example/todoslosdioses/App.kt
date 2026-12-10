package com.example.todoslosdioses

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.todoslosdioses.ui.MoviesScreen
import com.example.todoslosdioses.ui.navigation.AppNavHost

@Composable
fun App() {
    MaterialTheme {
        AppNavHost(modifier = Modifier.fillMaxSize())
    }
}
