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
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.engine.wordle.WordleGameGuide
import com.hmmmm.app.reloadAppSession
import com.hmmmm.app.theme.LocalHmmmmPalette
import com.hmmmm.app.ui.GameGuideDialog
import kotlinx.coroutines.launch

@Composable
fun WordleScreen(
    modifier: Modifier = Modifier,
    controller: WordleController = remember { WordleController() },
    darkMode: Boolean = true,
    onDarkModeChange: (Boolean) -> Unit = {},
) {
    val palette = LocalHmmmmPalette.current
    val gamesDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val settingsDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    val clipboardManager = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    LaunchedEffect(gamesDrawerState.currentValue, settingsDrawerState.currentValue) {
        if (gamesDrawerState.currentValue == DrawerValue.Closed &&
            settingsDrawerState.currentValue == DrawerValue.Closed
        ) {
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

    // Left Drawer: GAMES OF HMMMM
    ModalNavigationDrawer(
        drawerState = gamesDrawerState,
        gesturesEnabled = gamesDrawerState.isOpen,
        drawerContent = {
            GamesOfHmmmmDrawer(
                onCloseDrawer = {
                    coroutineScope.launch { gamesDrawerState.close() }
                },
            )
        },
    ) {
        // Right Drawer: Wordle Settings (rendered via RTL layout direction flip)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            ModalNavigationDrawer(
                drawerState = settingsDrawerState,
                gesturesEnabled = settingsDrawerState.isOpen,
                drawerContent = {
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        WordleSettingsDrawer(
                            hardMode = controller.hardMode,
                            canToggleHardMode = !controller.hardMode || controller.submittedGuesses.isEmpty(),
                            onToggleHardMode = { enabled ->
                                controller.onToggleHardMode(enabled)
                            },
                            darkMode = darkMode,
                            onDarkModeChange = onDarkModeChange,
                            onCloseDrawer = {
                                coroutineScope.launch { settingsDrawerState.close() }
                            },
                        )
                    }
                },
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                    Surface(
                        modifier = modifier
                            .fillMaxSize()
                            .focusRequester(focusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false

                                val isNewGameShortcut = event.key == Key.N &&
                                        event.isCtrlPressed &&
                                        event.isAltPressed &&
                                        !event.isMetaPressed
                                if (isNewGameShortcut) {
                                    controller.onNewGameClick()
                                    return@onPreviewKeyEvent true
                                }

                                if (event.isCtrlPressed || event.isMetaPressed || event.isAltPressed) {
                                    return@onPreviewKeyEvent false
                                }

                                when (event.key) {
                                    Key.Enter, Key.NumPadEnter -> {
                                        controller.onEnterClick()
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
                                onGamesMenuClick = {
                                    coroutineScope.launch { gamesDrawerState.open() }
                                },
                                onGuideClick = { showGuideDialog = true },
                                onSettingsMenuClick = {
                                    coroutineScope.launch { settingsDrawerState.open() }
                                },
                                onBrandClick = {
                                    reloadAppSession {
                                        controller.reloadPersistedSession()
                                        focusRequester.requestFocus()
                                    }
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
            }
        }
    }

    val activeShareText = controller.shareText
    if (activeShareText != null) {
        WordleShareDialog(
            guesses = controller.submittedGuesses,
            maxAttempts = controller.maxAttempts,
            gameStatus = controller.gameStatus,
            hardMode = controller.hardMode,
            revealedTarget = controller.revealedTarget,
            copiedFeedback = copiedFeedback,
            onCopy = {
                clipboardManager.setText(AnnotatedString(activeShareText))
                copiedFeedback = true
            },
            onDismiss = {
                controller.dismissShareText()
                focusRequester.requestFocus()
            },
        )
    }

    if (showGuideDialog) {
        GameGuideDialog(
            guide = WordleGameGuide,
            onDismiss = {
                showGuideDialog = false
                focusRequester.requestFocus()
            },
        )
    }
}

@Composable
private fun WordleTopBar(
    hardMode: Boolean,
    isGameOver: Boolean,
    onGamesMenuClick: () -> Unit,
    onSettingsMenuClick: () -> Unit,
    onBrandClick: () -> Unit,
    onNewGameClick: () -> Unit,
    onShareClick: () -> Unit,
    onGuideClick: () -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier
            .widthIn(max = 920.dp)
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        val palette = LocalHmmmmPalette.current
        val isCompact = maxWidth < 460.dp
        val logoTileSize = if (isCompact) 22.dp else 27.dp
        val logoFontSize = if (isCompact) 12.sp else 14.sp
        val iconBtnSize = if (isCompact) 32.dp else 36.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left controls: Games drawer + New button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                TopBarIconButton(
                    symbol = "☰",
                    size = iconBtnSize,
                    onClick = onGamesMenuClick,
                )

                TooltipBox(
                    positionProvider = TooltipDefaults.rememberTooltipPositionProvider(
                        positioning = TooltipAnchorPosition.Above,
                    ),
                    tooltip = {
                        PlainTooltip {
                            Text("New Game (Ctrl + Alt + N)")
                        }
                    },
                    state = rememberTooltipState(),
                ) {
                    OutlinedButton(
                        onClick = onNewGameClick,
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = if (isCompact) 10.dp else 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(36.dp),
                    ) {
                        Text(
                            text = "New",
                            color = palette.textPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
            }

            // Center: HMMMM Brand Logo (+ subtle Hard Mode dot so center width stays compact on mobile)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onBrandClick)
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 3.dp),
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
                            .size(logoTileSize)
                            .clip(RoundedCornerShape(4.dp))
                            .background(badgeColor)
                            .border(1.dp, palette.border, RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ch.toString(),
                            color = textColor,
                            fontSize = logoFontSize,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }

                if (hardMode) {
                    Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(palette.tilePresent),
                    )
                }
            }

            // Right controls: Guide + Share + Settings
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Button(
                    onClick = onShareClick,
                    enabled = isGameOver,
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = if (isCompact) 10.dp else 14.dp, vertical = 0.dp),
                    modifier = Modifier.height(36.dp),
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
                        maxLines = 1,
                        softWrap = false,
                    )
                }

                TopBarIconButton(
                    symbol = "?",
                    size = iconBtnSize,
                    onClick = onGuideClick,
                )

                TopBarIconButton(
                    symbol = "⚙",
                    size = iconBtnSize,
                    onClick = onSettingsMenuClick,
                )
            }
        }
    }
}

@Composable
private fun TopBarIconButton(
    symbol: String,
    size: Dp,
    onClick: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current
    Box(
        modifier = Modifier
            .size(size)
            .clip(RoundedCornerShape(8.dp))
            .background(palette.surfaceVariant)
            .border(1.dp, palette.border, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = symbol,
            color = palette.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun WordleShareDialog(
    guesses: List<List<EvaluatedTile>>,
    maxAttempts: Int,
    gameStatus: GameStatus,
    hardMode: Boolean,
    revealedTarget: String?,
    copiedFeedback: Boolean,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current
    val hardFlag = if (hardMode) "*" else ""
    val scoreText = when (gameStatus) {
        GameStatus.WON -> "${guesses.size}/$maxAttempts$hardFlag"
        GameStatus.LOST -> "X/$maxAttempts$hardFlag"
        GameStatus.IN_PROGRESS -> "?/$maxAttempts$hardFlag"
    }
    val statusHeadline = when (gameStatus) {
        GameStatus.WON -> "SOLVED IN ${guesses.size}"
        GameStatus.LOST -> "BETTER LUCK NEXT TIME"
        GameStatus.IN_PROGRESS -> "IN PROGRESS"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Share Result",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                )
                Box(
                    modifier = Modifier
                        .background(palette.accent, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = scoreText,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Styled Result Card with rendered Compose tiles (fixes broken Wasm emoji font rendering)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(palette.background, RoundedCornerShape(12.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(12.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "HMMMM — WORDLE",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.5.sp,
                            color = palette.textSecondary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = statusHeadline,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.textPrimary,
                        )
                        if (gameStatus == GameStatus.LOST && revealedTarget != null) {
                            Text(
                                text = "Word: ${revealedTarget.uppercase()}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.tilePresent,
                            )
                        }
                    }

                    // Rendered mini-tile grid matching the actual board evaluation
                    Column(
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        guesses.forEach { row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                row.forEach { tile ->
                                    val tileColor = when (tile.state) {
                                        TileState.CORRECT -> palette.tileCorrect
                                        TileState.PRESENT -> palette.tilePresent
                                        TileState.ABSENT -> palette.tileAbsent
                                        TileState.PENDING, TileState.EMPTY -> palette.surfaceVariant
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(22.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(tileColor),
                                    )
                                }
                            }
                        }
                    }

                    Text(
                        text = "hmmmm-letmesee.pages.dev",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                    )
                }

                if (copiedFeedback) {
                    Text(
                        text = "Copied emoji grid to clipboard!",
                        color = palette.accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onCopy,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = if (copiedFeedback) "Copied" else "Copy Result",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = palette.textSecondary)
            }
        },
    )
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
private fun GamesOfHmmmmDrawer(
    onCloseDrawer: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    ModalDrawerSheet(
        drawerContainerColor = palette.surface,
        drawerContentColor = palette.textPrimary,
        modifier = Modifier.width(290.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "GAMES OF HMMMM",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    color = palette.textPrimary,
                )
                TextButton(onClick = onCloseDrawer) {
                    Text("✕", fontSize = 16.sp, color = palette.textSecondary)
                }
            }

            HorizontalDivider(color = palette.border)

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                GameModeItem(
                    title = "Wordle",
                    subtitle = "The classic game. Speaks for itself.",
                    isActive = true,
                    isAvailable = true,
                    onClick = onCloseDrawer,
                )
                GameModeItem(
                    title = "Poople",
                    subtitle = "Get to POOP",
                    isActive = false,
                    isAvailable = false,
                    onClick = {},
                )
                GameModeItem(
                    title = "Dordle",
                    subtitle = "Solve two Wordle boards at once",
                    isActive = false,
                    isAvailable = false,
                    onClick = {},
                )
                GameModeItem(
                    title = "Quordle",
                    subtitle = "Four simultaneous Wordle grids",
                    isActive = false,
                    isAvailable = false,
                    onClick = {},
                )
            }
        }
    }
}

@Composable
private fun WordleSettingsDrawer(
    hardMode: Boolean,
    canToggleHardMode: Boolean,
    onToggleHardMode: (Boolean) -> Unit,
    darkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    onCloseDrawer: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    ModalDrawerSheet(
        drawerContainerColor = palette.surface,
        drawerContentColor = palette.textPrimary,
        modifier = Modifier.width(300.dp),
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
                Text(
                    text = "WORDLE SETTINGS",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.5.sp,
                    color = palette.textPrimary,
                )
                TextButton(onClick = onCloseDrawer) {
                    Text("✕", fontSize = 16.sp, color = palette.textSecondary)
                }
            }

            HorizontalDivider(color = palette.border)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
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
                Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
                    Text(
                        text = "Dark Theme",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.textPrimary,
                    )
                    Text(
                        text = if (darkMode) "Dark mode enabled" else "Light mode enabled",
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

            // Keyboard Shortcuts reference for desktop/keyboard players
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "KEYBOARD SHORTCUTS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = palette.textSecondary,
                )
                ShortcutRow(action = "New Game", keys = "Ctrl+Alt+N")
                ShortcutRow(action = "Submit / Next Round", keys = "Enter")
                ShortcutRow(action = "Delete Letter", keys = "Backspace")
            }
        }
    }
}

@Composable
private fun ShortcutRow(
    action: String,
    keys: String,
) {
    val palette = LocalHmmmmPalette.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = action,
            fontSize = 12.sp,
            color = palette.textSecondary,
        )
        Box(
            modifier = Modifier
                .background(palette.surfaceVariant, RoundedCornerShape(4.dp))
                .border(1.dp, palette.border, RoundedCornerShape(4.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp),
        ) {
            Text(
                text = keys,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
            )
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