package com.app.ziplinesample

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform