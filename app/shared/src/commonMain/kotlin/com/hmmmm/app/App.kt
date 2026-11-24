package com.hmmmm.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.hmmmm.app.theme.HmmmmAppTheme
import com.hmmmm.app.theme.HmmmmThemeStyle
import com.hmmmm.app.wordle.WordleScreen

@Composable
fun App() {
    var darkMode by remember { mutableStateOf(true) }
    var themeStyle by remember { mutableStateOf(HmmmmThemeStyle.CLASSIC) }

    HmmmmAppTheme(
        style = themeStyle,
        darkMode = darkMode,
    ) {
        WordleScreen(
            darkMode = darkMode,
            onDarkModeChange = { darkMode = it },
            themeStyle = themeStyle,
            onThemeStyleChange = { themeStyle = it },
        )
    }
}