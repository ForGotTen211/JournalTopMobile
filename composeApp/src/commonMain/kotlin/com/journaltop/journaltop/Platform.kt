package com.journaltop.journaltop

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform