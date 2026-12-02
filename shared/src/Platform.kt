package com.example.seasalemobile

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
