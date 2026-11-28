package com.hmmmm.app

import java.awt.Toolkit
import java.awt.datatransfer.StringSelection
import java.util.prefs.Preferences

actual object HmmmmStorage {
    private val prefs: Preferences = Preferences.userRoot().node("com/hmmmm/app")

    actual fun getString(key: String): String? =
        runCatching { prefs.get(key, null) }.getOrNull()

    actual fun putString(key: String, value: String) {
        runCatching {
            prefs.put(key, value)
            prefs.flush()
        }
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    onFallbackReload()
}

actual suspend fun copyTextToClipboard(text: String) {
    runCatching {
        Toolkit.getDefaultToolkit().systemClipboard.setContents(StringSelection(text), null)
    }
}