package com.example.todoslosdioses

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
