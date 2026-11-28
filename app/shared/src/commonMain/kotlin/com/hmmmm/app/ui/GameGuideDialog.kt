package com.hmmmm.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hmmmm.app.engine.GameGuide
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.theme.LocalHmmmmPalette

@Composable
fun GameGuideDialog(
    guide: GameGuide,
    onDismiss: () -> Unit,
) {
    val palette = LocalHmmmmPalette.current

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = palette.surface,
        titleContentColor = palette.textPrimary,
        textContentColor = palette.textPrimary,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = guide.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = guide.tagline,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = palette.textSecondary,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Rules bullets
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    guide.rules.forEach { rule ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Text(
                                text = "•",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.accent,
                            )
                            Text(
                                text = rule,
                                fontSize = 13.sp,
                                lineHeight = 18.sp,
                                color = palette.textPrimary,
                            )
                        }
                    }
                }

                HorizontalDivider(color = palette.border)

                Text(
                    text = "EXAMPLES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = palette.textSecondary,
                )

                guide.examples.forEach { example ->
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            example.tiles.forEach { tile ->
                                val bg = when (tile.state) {
                                    TileState.CORRECT -> palette.tileCorrect
                                    TileState.PRESENT -> palette.tilePresent
                                    TileState.ABSENT -> palette.tileAbsent
                                    TileState.PENDING, TileState.EMPTY -> Color.Transparent
                                }
                                val border = when (tile.state) {
                                    TileState.CORRECT -> palette.tileCorrect
                                    TileState.PRESENT -> palette.tilePresent
                                    TileState.ABSENT -> palette.tileAbsent
                                    TileState.PENDING -> palette.pendingBorder
                                    TileState.EMPTY -> palette.border
                                }
                                val fg = when (tile.state) {
                                    TileState.CORRECT, TileState.PRESENT, TileState.ABSENT -> Color.White
                                    TileState.PENDING, TileState.EMPTY -> palette.textPrimary
                                }

                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(bg)
                                        .border(1.5.dp, border, RoundedCornerShape(4.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = tile.letter.toString(),
                                        color = fg,
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                        Text(
                            text = example.caption,
                            fontSize = 12.sp,
                            color = palette.textSecondary,
                        )
                    }
                }

                if (guide.tips.isNotEmpty()) {
                    HorizontalDivider(color = palette.border)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        guide.tips.forEach { tip ->
                            Text(
                                text = tip,
                                fontSize = 12.sp,
                                lineHeight = 17.sp,
                                color = palette.textSecondary,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent),
                shape = RoundedCornerShape(8.dp),
            ) {
                Text("Got it", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
    )
}