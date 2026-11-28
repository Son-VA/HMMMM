package com.hmmmm.app

private val memoryFallback = mutableMapOf<String, String>()

actual object HmmmmStorage {
    actual fun getString(key: String): String? = memoryFallback[key]

    actual fun putString(key: String, value: String) {
        memoryFallback[key] = value
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    onFallbackReload()
}