package com.carvolf.carvolfbms

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
