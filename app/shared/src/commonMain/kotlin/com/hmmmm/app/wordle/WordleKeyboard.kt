package com.hmmmm.app.wordle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.theme.LocalHmmmmPalette

private val KeyRow1 = listOf('Q', 'W', 'E', 'R', 'T', 'Y', 'U', 'I', 'O', 'P')
private val KeyRow2 = listOf('A', 'S', 'D', 'F', 'G', 'H', 'J', 'K', 'L')
private val KeyRow3 = listOf('Z', 'X', 'C', 'V', 'B', 'N', 'M')

@Composable
fun WordleKeyboard(
    controller: WordleController,
    modifier: Modifier = Modifier,
) {
    val keyboardStates = controller.keyboardStates
    val isGameActive = controller.gameStatus == GameStatus.IN_PROGRESS
    val keyGap = 4.dp

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 430.dp)
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(keyGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Row 1: Q - P (10 units)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap),
            ) {
                KeyRow1.forEach { letter ->
                    LetterKey(
                        letter = letter,
                        state = keyboardStates[letter],
                        enabled = isGameActive,
                        onClick = { controller.onLetterClick(letter) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Row 2: A - L (0.5 + 9 + 0.5 = 10 units)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap),
            ) {
                Spacer(modifier = Modifier.weight(0.5f))
                KeyRow2.forEach { letter ->
                    LetterKey(
                        letter = letter,
                        state = keyboardStates[letter],
                        enabled = isGameActive,
                        onClick = { controller.onLetterClick(letter) },
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(modifier = Modifier.weight(0.5f))
            }

            // Row 3: ENTER + Z - M + Backspace (1.5 + 7 + 1.5 = 10 units)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(keyGap),
            ) {
                ActionKey(
                    label = "ENTER",
                    fontSizeSp = 11f,
                    enabled = isGameActive,
                    onClick = controller::onEnterClick,
                    modifier = Modifier.weight(1.5f),
                )
                KeyRow3.forEach { letter ->
                    LetterKey(
                        letter = letter,
                        state = keyboardStates[letter],
                        enabled = isGameActive,
                        onClick = { controller.onLetterClick(letter) },
                        modifier = Modifier.weight(1f),
                    )
                }
                ActionKey(
                    label = "⌫",
                    fontSizeSp = 16f,
                    enabled = isGameActive,
                    onClick = controller::onBackspaceClick,
                    modifier = Modifier.weight(1.5f),
                )
            }
        }
    }
}

@Composable
private fun LetterKey(
    letter: Char,
    state: TileState?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHmmmmPalette.current
    val targetColor = when (state) {
        TileState.CORRECT -> palette.tileCorrect
        TileState.PRESENT -> palette.tilePresent
        TileState.ABSENT -> palette.tileAbsent
        TileState.PENDING, TileState.EMPTY, null -> palette.keyDefault
    }
    val textColor = when (state) {
        TileState.CORRECT, TileState.PRESENT, TileState.ABSENT -> Color.White
        TileState.PENDING, TileState.EMPTY, null -> palette.keyText
    }
    val backgroundColor by animateColorAsState(
        targetValue = targetColor,
        animationSpec = tween(durationMillis = 260),
    )

    KeyboardKeyContainer(
        label = letter.toString(),
        fontSizeSp = 14f,
        backgroundColor = backgroundColor,
        contentColor = textColor,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun ActionKey(
    label: String,
    fontSizeSp: Float,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHmmmmPalette.current
    KeyboardKeyContainer(
        label = label,
        fontSizeSp = fontSizeSp,
        backgroundColor = palette.keyDefault,
        contentColor = palette.keyText,
        enabled = enabled,
        onClick = onClick,
        modifier = modifier,
    )
}

@Composable
private fun KeyboardKeyContainer(
    label: String,
    fontSizeSp: Float,
    backgroundColor: Color,
    contentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = modifier
            .height(46.dp)
            .clip(shape)
            .background(backgroundColor)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            color = contentColor,
            fontSize = fontSizeSp.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
    }
}