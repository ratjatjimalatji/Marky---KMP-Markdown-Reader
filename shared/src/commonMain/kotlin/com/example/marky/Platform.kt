package com.example.marky

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform