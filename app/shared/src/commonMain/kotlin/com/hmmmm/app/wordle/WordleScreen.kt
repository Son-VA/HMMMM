package com.hmmmm.app.wordle

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.theme.HmmmmThemeStyle
import com.hmmmm.app.theme.LocalHmmmmPalette
import com.hmmmm.app.theme.resolveHmmmmPalette
import kotlinx.coroutines.launch

private const val HMMMM_HOME_URL = "https://hmmmm-letmesee.pages.dev"

@Composable
fun WordleScreen(
    controller: WordleController = remember { WordleController() },
    darkMode: Boolean = true,
    onDarkModeChange: (Boolean) -> Unit = {},
    themeStyle: HmmmmThemeStyle = HmmmmThemeStyle.CLASSIC,
    onThemeStyleChange: (HmmmmThemeStyle) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val palette = LocalHmmmmPalette.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val clipboardManager = LocalClipboardManager.current
    val uriHandler = LocalUriHandler.current
    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(drawerState.currentValue) {
        if (drawerState.currentValue == DrawerValue.Closed) {
            focusRequester.requestFocus()
        }
    }

    LaunchedEffect(controller.shareText) {
        copiedFeedback = false
    }

    val bannerText = when {
        controller.message != null -> controller.message
        controller.gameStatus == GameStatus.LOST && controller.revealedTarget != null -> {
            controller.revealedTarget?.uppercase()
        }
        else -> null
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HmmmmSidebarDrawer(
                hardMode = controller.hardMode,
                canToggleHardMode = !controller.hardMode || controller.submittedGuesses.isEmpty(),
                onToggleHardMode = { enabled ->
                    controller.onToggleHardMode(enabled)
                },
                darkMode = darkMode,
                onDarkModeChange = onDarkModeChange,
                selectedTheme = themeStyle,
                onSelectTheme = onThemeStyleChange,
                onCloseDrawer = {
                    coroutineScope.launch { drawerState.close() }
                },
            )
        },
    ) {
        Surface(
            modifier = modifier
                .fillMaxSize()
                .focusRequester(focusRequester)
                .focusable()
                .onPreviewKeyEvent { event ->
                    if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                    // Shortcut: Alt + N starts a new game immediately
                    if (event.isAltPressed && !event.isCtrlPressed && !event.isMetaPressed && event.key == Key.N) {
                        controller.onNewGameClick()
                        return@onPreviewKeyEvent true
                    }

                    if (event.isCtrlPressed || event.isMetaPressed || event.isAltPressed) {
                        return@onPreviewKeyEvent false
                    }

                    when (event.key) {
                        Key.Enter, Key.NumPadEnter -> {
                            if (controller.gameStatus != GameStatus.IN_PROGRESS && controller.shareText == null) {
                                controller.onNewGameClick()
                            } else {
                                controller.onEnterClick()
                            }
                            true
                        }
                        Key.Backspace, Key.Delete -> {
                            controller.onBackspaceClick()
                            true
                        }
                        else -> {
                            val codePoint = event.utf16CodePoint
                            if (codePoint in 65..90 || codePoint in 97..122) {
                                controller.onLetterClick(codePoint.toChar().uppercaseChar())
                                true
                            } else {
                                false
                            }
                        }
                    }
                },
            color = palette.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                WordleTopBar(
                    hardMode = controller.hardMode,
                    isGameOver = controller.gameStatus != GameStatus.IN_PROGRESS,
                    onMenuClick = {
                        coroutineScope.launch { drawerState.open() }
                    },
                    onBrandClick = {
                        runCatching { uriHandler.openUri(HMMMM_HOME_URL) }
                    },
                    onNewGameClick = {
                        controller.onNewGameClick()
                        focusRequester.requestFocus()
                    },
                    onShareClick = controller::onShareClick,
                )

                HorizontalDivider(color = palette.border, thickness = 1.dp)

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = bannerText != null,
                        enter = fadeIn() + slideInVertically { -it / 2 },
                        exit = fadeOut() + slideOutVertically { -it / 2 },
                    ) {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = palette.textPrimary,
                                    shape = RoundedCornerShape(6.dp),
                                )
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = bannerText.orEmpty(),
                                color = palette.background,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    val showSideDecor = maxWidth >= 820.dp

                    Row(
                        modifier = Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        if (showSideDecor) {
                            SideThemeDecoration(
                                isLeft = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
                            )
                        }

                        WordleBoard(
                            controller = controller,
                            modifier = Modifier
                                .then(if (showSideDecor) Modifier.widthIn(max = 420.dp) else Modifier.weight(1f))
                                .fillMaxHeight()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                        )

                        if (showSideDecor) {
                            SideThemeDecoration(
                                isLeft = false,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(horizontal = 24.dp, vertical = 16.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                WordleKeyboard(
                    controller = controller,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    val activeShareText = controller.shareText
    if (activeShareText != null) {
        AlertDialog(
            onDismissRequest = {
                controller.dismissShareText()
                focusRequester.requestFocus()
            },
            containerColor = palette.surface,
            titleContentColor = palette.textPrimary,
            textContentColor = palette.textPrimary,
            title = {
                Text(
                    text = "Share Result",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = palette.background,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                            .padding(12.dp),
                    ) {
                        Text(
                            text = activeShareText,
                            color = palette.textPrimary,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        )
                    }
                    if (copiedFeedback) {
                        Text(
                            text = "Copied to clipboard!",
                            color = palette.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(activeShareText))
                        copiedFeedback = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                ) {
                    Text("Copy", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        controller.dismissShareText()
                        focusRequester.requestFocus()
                    },
                ) {
                    Text("Close", color = palette.textSecondary)
                }
            },
        )
    }
}

@Composable
private fun WordleTopBar(
    hardMode: Boolean,
    isGameOver: Boolean,
    onMenuClick: () -> Unit,
    onBrandClick: () -> Unit,
    onNewGameClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    Row(
        modifier = Modifier
            .widthIn(max = 920.dp)
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Sidebar trigger button
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(palette.surfaceVariant)
                    .border(1.dp, palette.border, RoundedCornerShape(8.dp))
                    .clickable(onClick = onMenuClick),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "☰",
                    color = palette.textPrimary,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            OutlinedButton(
                onClick = onNewGameClick,
                shape = RoundedCornerShape(8.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "New",
                        color = palette.textPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "Alt+N",
                        color = palette.textSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }

        // Decorated HMMMM Brand Logo linking to the main site
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onBrandClick)
                .padding(horizontal = 6.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            val letters = listOf('H', 'M', 'M', 'M', 'M')
            letters.forEachIndexed { idx, ch ->
                val badgeColor = when (idx) {
                    0 -> palette.tileCorrect
                    2 -> palette.tilePresent
                    else -> palette.surfaceVariant
                }
                val textColor = if (idx == 0 || idx == 2) Color.White else palette.textPrimary
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(badgeColor)
                        .border(1.dp, palette.border, RoundedCornerShape(5.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = ch.toString(),
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }

            if (hardMode) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(
                    modifier = Modifier
                        .background(palette.tilePresent, RoundedCornerShape(4.dp))
                        .padding(horizontal = 5.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = "HARD",
                        color = Color.White,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        }

        Button(
            onClick = onShareClick,
            enabled = isGameOver,
            shape = RoundedCornerShape(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = palette.accent,
                disabledContainerColor = palette.surfaceVariant,
            ),
        ) {
            Text(
                text = "Share",
                color = if (isGameOver) Color.White else palette.textSecondary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun SideThemeDecoration(
    isLeft: Boolean,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHmmmmPalette.current

    Canvas(modifier = modifier) {
        val tileDim = 34.dp.toPx()
        val gap = 10.dp.toPx()
        val cols = 3
        val rows = 6

        val startX = if (isLeft) size.width - (cols * (tileDim + gap)) else 0f
        val startY = (size.height - (rows * (tileDim + gap))) / 2f

        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val patternIndex = (r + c + if (isLeft) 0 else 1) % 4
                val fill = when (patternIndex) {
                    0 -> palette.sideDecorPrimary
                    1 -> palette.sideDecorSecondary
                    else -> Color.Transparent
                }
                val stroke = palette.border.copy(alpha = 0.45f)

                val x = startX + c * (tileDim + gap)
                val y = startY + r * (tileDim + gap)

                if (fill != Color.Transparent) {
                    drawRoundRect(
                        color = fill,
                        topLeft = Offset(x, y),
                        size = Size(tileDim, tileDim),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
                drawRoundRect(
                    color = stroke,
                    topLeft = Offset(x, y),
                    size = Size(tileDim, tileDim),
                    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()),
                )
            }
        }
    }
}

@Composable
private fun HmmmmSidebarDrawer(
    hardMode: Boolean,
    canToggleHardMode: Boolean,
    onToggleHardMode: (Boolean) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    selectedTheme: HmmmmThemeStyle,
    onSelectTheme: (HmmmmThemeStyle) -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    ModalDrawerSheet(
        drawerContainerColor = palette.surface,
        drawerContentColor = palette.textPrimary,
        modifier = Modifier.width(310.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "HMMMM",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = "Puzzle Suite & Settings",
                        fontSize = 12.sp,
                        color = palette.textSecondary,
                    )
                }
                TextButton(onClick = onCloseDrawer) {
                    Text("✕", fontSize = 16.sp, color = palette.textSecondary)
                }
            }

            HorizontalDivider(color = palette.border)

            // Section 1: Games by HMMMM
            Text(
                text = "GAMES BY HMMMM",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = palette.textSecondary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                GameModeItem(
                    title = "Wordle",
                    subtitle = "Classic 5-letter word puzzle",
                    isActive = true,
                    isAvailable = true,
                    onClick = onCloseDrawer,
                )
                GameModeItem(
                    title = "Dordle",
                    subtitle = "Solve two boards at once",
                    isActive = false,
                    isAvailable = false,
                    onClick = {},
                )
                GameModeItem(
                    title = "Quordle",
                    subtitle = "Four simultaneous grids",
                    isActive = false,
                    isAvailable = false,
                    onClick = {},
                )
            }

            HorizontalDivider(color = palette.border)

            // Section 2: Gameplay & Appearance
            Text(
                text = "GAMEPLAY & DISPLAY",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = palette.textSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                    Text(
                        text = "Hard Mode",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = if (canToggleHardMode) {
                            "Revealed hints must be used in subsequent guesses"
                        } else {
                            "Can only be enabled at the start of a round"
                        },
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                    )
                }
                Switch(
                    checked = hardMode,
                    onCheckedChange = onToggleHardMode,
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.accent),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Dark Mode",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = if (darkMode) "Dark canvas active" else "Light canvas active",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                    )
                }
                Switch(
                    checked = darkMode,
                    onCheckedChange = onDarkModeChange,
                    colors = SwitchDefaults.colors(checkedTrackColor = palette.accent),
                )
            }

            HorizontalDivider(color = palette.border)

            // Section 3: Themes
            Text(
                text = "BOARD & SIDE THEME",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
                color = palette.textSecondary,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                HmmmmThemeStyle.entries.forEach { style ->
                    val previewPalette = resolveHmmmmPalette(style, darkMode)
                    val isSelected = style == selectedTheme

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isSelected) palette.surfaceVariant else Color.Transparent)
                            .border(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) palette.accent else palette.border,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .clickable { onSelectTheme(style) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = style.displayName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                            )
                            Text(
                                text = style.subtitle,
                                fontSize = 11.sp,
                                color = palette.textSecondary,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(previewPalette.tileCorrect),
                            )
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(previewPalette.tilePresent),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameModeItem(
    title: String,
    subtitle: String,
    isActive: Boolean,
    isAvailable: Boolean,
    onClick: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isActive) palette.surfaceVariant else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (isActive) palette.accent else palette.border,
                shape = RoundedCornerShape(8.dp),
            )
            .clickable(enabled = isAvailable, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isAvailable) palette.textPrimary else palette.textSecondary,
            )
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = palette.textSecondary,
            )
        }

        if (isActive) {
            Box(
                modifier = Modifier
                    .background(palette.accent, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "PLAYING",
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        } else if (!isAvailable) {
            Box(
                modifier = Modifier
                    .background(palette.surfaceVariant, RoundedCornerShape(4.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "SOON",
                    color = palette.textSecondary,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}