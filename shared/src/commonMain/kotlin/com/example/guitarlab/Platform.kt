package com.example.guitarlab

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
