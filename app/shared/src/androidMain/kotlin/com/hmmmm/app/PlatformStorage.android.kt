package com.hmmmm.app

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.SharedPreferences

actual object HmmmmStorage {
    private var appContext: Context? = null
    private var prefs: SharedPreferences? = null
    private val memoryFallback = mutableMapOf<String, String>()

    fun init(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (prefs == null) {
            prefs = ctx.getSharedPreferences("hmmmm_prefs", Context.MODE_PRIVATE)
        }
    }

    internal fun contextOrNull(): Context? = appContext

    actual fun getString(key: String): String? =
        prefs?.getString(key, null) ?: memoryFallback[key]

    actual fun putString(key: String, value: String) {
        memoryFallback[key] = value
        prefs?.edit()?.putString(key, value)?.apply()
    }
}

actual fun reloadAppSession(onFallbackReload: () -> Unit) {
    onFallbackReload()
}

actual suspend fun copyTextToClipboard(text: String) {
    val ctx = HmmmmStorage.contextOrNull() ?: return
    val clipboard = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    clipboard.setPrimaryClip(ClipData.newPlainText("HMMMM Result", text))
}