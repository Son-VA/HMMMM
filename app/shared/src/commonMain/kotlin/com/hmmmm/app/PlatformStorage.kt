package com.hmmmm.app

expect object HmmmmStorage {
    fun getString(key: String): String?
    fun putString(key: String, value: String)
}

expect fun reloadAppSession(onFallbackReload: () -> Unit)

expect suspend fun copyTextToClipboard(text: String)