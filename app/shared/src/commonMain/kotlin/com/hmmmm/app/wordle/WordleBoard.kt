package com.hmmmm.app.wordle

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.TileState

private val TileCorrectFill = Color(0xFF538D4E)
private val TilePresentFill = Color(0xFFB59F3B)
private val TileAbsentFill = Color(0xFF3A3A3C)
private val TileEmptyBorder = Color(0xFF3A3A3C)
private val TilePendingBorder = Color(0xFF818384)

@Composable
fun WordleBoard(
    controller: WordleController,
    modifier: Modifier = Modifier,
    wordLength: Int = 5,
    maxAttempts: Int = 6,
) {
    val submitted = controller.submittedGuesses
    val currentInput = controller.currentInput
    val gridGap = 6.dp

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val availableWidth = (maxWidth - gridGap * (wordLength - 1)) / wordLength
        val availableHeight = (maxHeight - gridGap * (maxAttempts - 1)) / maxAttempts
        val tileSize = minOf(availableWidth, availableHeight).coerceIn(36.dp, 64.dp)

        Column(
            verticalArrangement = Arrangement.spacedBy(gridGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(maxAttempts) { rowIndex ->
                val rowTiles = submitted.getOrNull(rowIndex)

                Row(
                    horizontalArrangement = Arrangement.spacedBy(gridGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(wordLength) { colIndex ->
                        val tile = when {
                            rowTiles != null -> {
                                rowTiles.getOrNull(colIndex) ?: EvaluatedTile(' ', TileState.EMPTY)
                            }
                            rowIndex == submitted.size -> {
                                val letter = currentInput.getOrNull(colIndex)
                                if (letter != null) {
                                    EvaluatedTile(letter, TileState.PENDING)
                                } else {
                                    EvaluatedTile(' ', TileState.EMPTY)
                                }
                            }
                            else -> EvaluatedTile(' ', TileState.EMPTY)
                        }

                        WordleTileCell(
                            tile = tile,
                            tileSize = tileSize,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WordleTileCell(
    tile: EvaluatedTile,
    tileSize: Dp,
) {
    val targetBackground = when (tile.state) {
        TileState.CORRECT -> TileCorrectFill
        TileState.PRESENT -> TilePresentFill
        TileState.ABSENT -> TileAbsentFill
        TileState.PENDING, TileState.EMPTY -> Color.Transparent
    }

    val targetBorder = when (tile.state) {
        TileState.CORRECT -> TileCorrectFill
        TileState.PRESENT -> TilePresentFill
        TileState.ABSENT -> TileAbsentFill
        TileState.PENDING -> TilePendingBorder
        TileState.EMPTY -> TileEmptyBorder
    }

    val contentColor = when (tile.state) {
        TileState.CORRECT, TileState.PRESENT, TileState.ABSENT -> Color.White
        TileState.PENDING, TileState.EMPTY -> MaterialTheme.colorScheme.onBackground
    }

    val backgroundColor by animateColorAsState(targetValue = targetBackground)
    val borderColor by animateColorAsState(targetValue = targetBorder)
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = Modifier
            .size(tileSize)
            .clip(shape)
            .background(backgroundColor)
            .border(width = 2.dp, color = borderColor, shape = shape),
        contentAlignment = Alignment.Center,
    ) {
        val displayChar = if (tile.letter == ' ') "" else tile.letter.uppercaseChar().toString()
        Text(
            text = displayChar,
            color = contentColor,
            fontSize = (tileSize.value * 0.52f).sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
    }
}