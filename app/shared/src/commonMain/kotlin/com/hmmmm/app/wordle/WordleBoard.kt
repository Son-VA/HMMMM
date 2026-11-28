package com.hmmmm.app.wordle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.theme.LocalHmmmmPalette
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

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

    var animatedRowCount by remember { mutableStateOf(submitted.size) }
    LaunchedEffect(submitted.size) {
        if (submitted.size < animatedRowCount) {
            animatedRowCount = submitted.size
        }
    }

    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center,
    ) {
        val availableWidth = (maxWidth - gridGap * (wordLength - 1)) / wordLength
        val availableHeight = (maxHeight - gridGap * (maxAttempts - 1)) / maxAttempts
        val tileSize = minOf(availableWidth, availableHeight).coerceIn(36.dp, 62.dp)

        Column(
            verticalArrangement = Arrangement.spacedBy(gridGap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            repeat(maxAttempts) { rowIndex ->
                val rowTiles = submitted.getOrNull(rowIndex)
                val shouldAnimateFlip = rowTiles != null && rowIndex >= animatedRowCount

                if (shouldAnimateFlip) {
                    LaunchedEffect(rowIndex, submitted.size) {
                        animatedRowCount = maxOf(animatedRowCount, rowIndex + 1)
                    }
                }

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
                            colIndex = colIndex,
                            animateFlip = shouldAnimateFlip,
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
    colIndex: Int,
    animateFlip: Boolean,
) {
    val palette = LocalHmmmmPalette.current
    val popScale = remember { Animatable(1f) }
    val flipAngle = remember { Animatable(0f) }
    var colorRevealed by remember(tile.state, animateFlip) {
        mutableStateOf(!animateFlip || tile.state == TileState.EMPTY || tile.state == TileState.PENDING)
    }

    // Pop animation when typing a letter into an active cell
    LaunchedEffect(tile.letter, tile.state) {
        if (tile.state == TileState.PENDING && tile.letter != ' ') {
            popScale.snapTo(1.13f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium,
                ),
            )
        } else {
            popScale.snapTo(1f)
        }
    }

    // Sequential card-flip reveal when a guess row is evaluated
    LaunchedEffect(tile.state, animateFlip) {
        if (animateFlip && (tile.state == TileState.CORRECT || tile.state == TileState.PRESENT || tile.state == TileState.ABSENT)) {
            colorRevealed = false
            delay((colIndex * 140L).milliseconds)
            flipAngle.animateTo(
                targetValue = 90f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            )
            colorRevealed = true
            flipAngle.snapTo(-90f)
            flipAngle.animateTo(
                targetValue = 0f,
                animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
            )
        } else {
            flipAngle.snapTo(0f)
            colorRevealed = true
        }
    }

    val effectiveState = if (colorRevealed) tile.state else TileState.PENDING

    val targetBackground = when (effectiveState) {
        TileState.CORRECT -> palette.tileCorrect
        TileState.PRESENT -> palette.tilePresent
        TileState.ABSENT -> palette.tileAbsent
        TileState.PENDING, TileState.EMPTY -> Color.Transparent
    }

    val targetBorder = when (effectiveState) {
        TileState.CORRECT -> palette.tileCorrect
        TileState.PRESENT -> palette.tilePresent
        TileState.ABSENT -> palette.tileAbsent
        TileState.PENDING -> palette.pendingBorder
        TileState.EMPTY -> palette.border
    }

    val contentColor = when (effectiveState) {
        TileState.CORRECT, TileState.PRESENT, TileState.ABSENT -> Color.White
        TileState.PENDING, TileState.EMPTY -> palette.textPrimary
    }

    val backgroundColor by animateColorAsState(
        targetValue = targetBackground,
        animationSpec = tween(durationMillis = 180),
    )
    val borderColor by animateColorAsState(
        targetValue = targetBorder,
        animationSpec = tween(durationMillis = 180),
    )
    val shape = RoundedCornerShape(4.dp)

    Box(
        modifier = Modifier
            .size(tileSize)
            .graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
                rotationX = flipAngle.value
                cameraDistance = 12f * density
            }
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