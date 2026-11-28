package com.hmmmm.app.engine.wordle

import com.hmmmm.app.engine.GameGuide
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.engine.buildGameGuide
import com.hmmmm.app.engine.guideRow

val WordleGameGuide: GameGuide = buildGameGuide(
    modeId = "wordle",
    title = "HOW TO PLAY WORDLE",
    tagline = "Guess the 5-letter word in 6 tries.",
    rules = listOf(
        "Each guess must be a valid 5-letter English word.",
        "Press Enter to submit your guess.",
        "After each guess, tile colors show how close your guess was to the target word.",
    ),
    examples = listOf(
        guideRow(
            word = "HMMMM",
            TileState.CORRECT, TileState.PENDING, TileState.PENDING, TileState.PENDING, TileState.PENDING,
            caption = "H is in the word and in the correct spot.",
        ),
        guideRow(
            word = "HMMMM",
            TileState.PRESENT, TileState.PENDING, TileState.PENDING, TileState.PENDING, TileState.PENDING,
            caption = "H is in the word but in the wrong spot.",
        ),
        guideRow(
            word = "HMMMM",
            TileState.ABSENT, TileState.PENDING, TileState.PENDING, TileState.PENDING, TileState.PENDING,
            caption = "H is not in the word in any spot.",
        ),
    ),
    tips = listOf(
        "Hard Mode: Any revealed hints must be used in subsequent guesses.",
        "Duplicate letters are evaluated individually - a second identical letter only lights up if the target word actually contains more than one.",
    ),
)