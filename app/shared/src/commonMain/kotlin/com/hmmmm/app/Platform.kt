package com.hmmmm.app

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform