package com.ctaiot.cmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform