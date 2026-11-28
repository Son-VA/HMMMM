package com.hmmmm.app

import web.clipboard.writeText
import web.navigator.navigator
import web.storage.localStorage
import web.window.window

actual object HmmmmStorage {
    actual fun getString(key: String): String? =
        runCatching { localStorage.getItem(key) }.getOrNull()

    actual fun putString(key: String, value: String) {
        runCatching { localStorage.setItem(key, value) }
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    val result = runCatching { window.location.reload() }
    if (result.isFailure) onFallbackReload()
}

actual suspend fun copyTextToClipboard(text: String) {
    runCatching {
        navigator.clipboard.writeText(text)
    }
}