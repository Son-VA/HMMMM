package com.hmmmm.app.wordle

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.GameStatus

private val ScreenBackground = Color(0xFF121213)
private val HeaderDividerColor = Color(0xFF3A3A3C)
private val BannerBackground = Color(0xFFF8F8F8)
private val BannerTextColor = Color(0xFF121213)
private val AccentGreen = Color(0xFF538D4E)

@Composable
fun WordleScreen(
    controller: WordleController = remember { WordleController() },
    modifier: Modifier = Modifier,
) {
    val focusRequester = remember { FocusRequester() }
    val clipboardManager = LocalClipboardManager.current
    var copiedFeedback by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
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

    Surface(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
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
        color = ScreenBackground,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            WordleTopBar(
                isGameOver = controller.gameStatus != GameStatus.IN_PROGRESS,
                onNewGameClick = {
                    controller.onNewGameClick()
                    focusRequester.requestFocus()
                },
                onShareClick = controller::onShareClick,
            )

            HorizontalDivider(color = HeaderDividerColor, thickness = 1.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.Center,
            ) {
                androidx.compose.animation.AnimatedVisibility(
                    visible = bannerText != null,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = BannerBackground,
                                shape = RoundedCornerShape(6.dp),
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = bannerText.orEmpty(),
                            color = BannerTextColor,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            WordleBoard(
                controller = controller,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            WordleKeyboard(
                controller = controller,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }

    val activeShareText = controller.shareText
    if (activeShareText != null) {
        AlertDialog(
            onDismissRequest = {
                controller.dismissShareText()
                focusRequester.requestFocus()
            },
            containerColor = Color(0xFF1E1E20),
            titleContentColor = Color.White,
            textContentColor = Color.White,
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
                                color = ScreenBackground,
                                shape = RoundedCornerShape(8.dp),
                            )
                            .padding(12.dp),
                    ) {
                        Text(
                            text = activeShareText,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 15.sp,
                            lineHeight = 20.sp,
                        )
                    }
                    if (copiedFeedback) {
                        Text(
                            text = "Copied to clipboard!",
                            color = AccentGreen,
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
                    colors = ButtonDefaults.buttonColors(containerColor = AccentGreen),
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
                    Text("Close", color = Color.LightGray)
                }
            },
        )
    }
}

@Composable
private fun WordleTopBar(
    isGameOver: Boolean,
    onNewGameClick: () -> Unit,
    onShareClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .widthIn(max = 600.dp)
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        OutlinedButton(
            onClick = onNewGameClick,
            shape = RoundedCornerShape(6.dp),
        ) {
            Text(
                text = "New Game",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }

        Text(
            text = "HMMMM",
            color = Color.White,
            fontSize = 26.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 3.sp,
        )

        Button(
            onClick = onShareClick,
            enabled = isGameOver,
            shape = RoundedCornerShape(6.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AccentGreen,
                disabledContainerColor = Color(0xFF2C2C2E),
            ),
        ) {
            Text(
                text = "Share",
                color = if (isGameOver) Color.White else Color.Gray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}