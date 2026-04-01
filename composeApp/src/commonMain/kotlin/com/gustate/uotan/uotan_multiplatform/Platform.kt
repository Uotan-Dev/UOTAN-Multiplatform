package com.gustate.uotan.uotan_multiplatform

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform