package com.hmmmm.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hmmmm.app.theme.HmmmmAppTheme
import com.hmmmm.app.wordle.WordleScreen
import androidx.compose.ui.tooling.preview.Preview

@Composable
fun App() {
    var darkMode by remember {
        mutableStateOf(HmmmmStorage.getString("app.darkMode")?.toBooleanStrictOrNull() ?: true)
    }

    HmmmmAppTheme(darkMode = darkMode) {
        WordleScreen(
            darkMode = darkMode,
            onDarkModeChange = { enabled ->
                darkMode = enabled
                HmmmmStorage.putString("app.darkMode", enabled.toString())
            },
        )
    }
}

@Preview(name = "Mobile (360x800)", widthDp = 360, heightDp = 800)
@Composable
private fun AppMobilePreview() {
    App()
}

@Preview(name = "Desktop (1280x800)", widthDp = 1280, heightDp = 800)
@Composable
private fun AppDesktopPreview() {
    App()
}