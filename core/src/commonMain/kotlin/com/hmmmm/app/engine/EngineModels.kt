package com.hmmmm.app.engine

enum class TileState {
    EMPTY,
    PENDING,
    ABSENT,
    PRESENT,
    CORRECT
}

enum class GameStatus {
    IN_PROGRESS,
    WON,
    LOST
}

data class EvaluatedTile(
    val letter: Char,
    val state: TileState
)

data class GuessResult(
    val isValidWord: Boolean,
    val errorMessage: String? = null,
    val tiles: List<EvaluatedTile> = emptyList(),
    val status: GameStatus = GameStatus.IN_PROGRESS
)

/**
 * Contract
 */
interface DleGameMode {
    val modeId: String
    val displayName: String
    val wordLength: Int
    val maxAttempts: Int
    val status: GameStatus
    val guesses: List<List<EvaluatedTile>>

    fun startNewGame(targetWord: String)
    fun submitGuess(guess: String): GuessResult
    fun getKeyboardStates(): Map<Char, TileState>
    fun generateShareText(puzzleNumber: Int? = null): String
}

