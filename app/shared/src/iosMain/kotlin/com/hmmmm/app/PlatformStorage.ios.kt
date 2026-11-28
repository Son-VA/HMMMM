package com.hmmmm.app

import platform.Foundation.NSUserDefaults
import platform.UIKit.UIPasteboard

actual object HmmmmStorage {
    actual fun getString(key: String): String? =
        NSUserDefaults.standardUserDefaults.stringForKey(key)

    actual fun putString(key: String, value: String) {
        NSUserDefaults.standardUserDefaults.setObject(value, forKey = key)
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    onFallbackReload()
}

actual suspend fun copyTextToClipboard(text: String) {
    UIPasteboard.generalPasteboard.string = text
}