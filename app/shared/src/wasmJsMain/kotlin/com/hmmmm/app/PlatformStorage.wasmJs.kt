package com.hmmmm.app

import kotlinx.browser.window
import kotlinx.coroutines.await

actual object HmmmmStorage {
    actual fun getString(key: String): String? =
        runCatching { window.localStorage.getItem(key) }.getOrNull()

    actual fun putString(key: String, value: String) {
        runCatching { window.localStorage.setItem(key, value) }
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    val result = runCatching { window.location.reload() }
    if (result.isFailure) onFallbackReload()
}

actual suspend fun copyTextToClipboard(text: String) {
    runCatching {
        window.navigator.clipboard.writeText(text).await<JsAny?>()
    }
}