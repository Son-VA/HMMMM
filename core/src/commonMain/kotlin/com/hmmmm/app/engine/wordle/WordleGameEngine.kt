package com.hmmmm.app.engine.wordle

import com.hmmmm.app.engine.DleGameMode
import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.engine.GuessResult
import com.hmmmm.app.engine.TileState

class WordleGameEngine(
    private val dictionary: WordDictionary = FullWordleDictionary,
    override val maxAttempts: Int = 6,
    initialTargetWord: String? = null
) : DleGameMode {

    override val modeId: String = "wordle"
    override val displayName: String = "Wordle"
    override val wordLength: Int = dictionary.wordLength

    private var targetWord: String = ""

    private var _status: GameStatus = GameStatus.IN_PROGRESS
    override val status: GameStatus
        get() = _status

    private val _guesses = mutableListOf<List<EvaluatedTile>>()
    override val guesses: List<List<EvaluatedTile>>
        get() = _guesses.toList()

    init {
        val startingTarget = initialTargetWord ?: dictionary.getRandomTargetWord()
        startNewGame(startingTarget)
    }

    override fun startNewGame(targetWord: String) {
        val normalized = targetWord.trim().uppercase()
        require(normalized.length == wordLength && normalized.all { it in 'A'..'Z' }) {
            "Target word must be $wordLength letters A-Z, got: '$targetWord'"
        }
        this.targetWord = normalized
        this._guesses.clear()
        this._status = GameStatus.IN_PROGRESS
    }

    fun startRandomGame() {
        startNewGame(dictionary.getRandomTargetWord())
    }

    /**
     * Reveals target word after the game finishes.
     */
    fun getRevealedTargetWord(): String? {
        return if (_status != GameStatus.IN_PROGRESS) targetWord else null
    }

    override fun submitGuess(guess: String): GuessResult {
        if (_status != GameStatus.IN_PROGRESS) {
            return GuessResult(
                isValidWord = false,
                errorMessage = "The game has finished.",
                status = _status
            )
        }

        val normalized = guess.trim().uppercase()

        if (normalized.length != wordLength) {
            return GuessResult(
                isValidWord = false,
                errorMessage = "Not enough letters.",
                status = _status
            )
        }

        if (!normalized.all { it in 'A'..'Z' }) {
            return GuessResult(
                isValidWord = false,
                errorMessage = "Letters only",
                status = _status
            )
        }

        if (!dictionary.isValidWord(normalized)) {
            return GuessResult(
                isValidWord = false,
                errorMessage = "Not in word list",
                status = _status
            )
        }

        val evaluatedRow = WordleEvaluator.evaluate(normalized, targetWord)
        _guesses.add(evaluatedRow)

        _status = when {
            normalized == targetWord -> GameStatus.WON
            _guesses.size >= maxAttempts -> GameStatus.LOST
            else -> GameStatus.IN_PROGRESS
        }

        return GuessResult(
            isValidWord = true,
            tiles = evaluatedRow,
            status = _status
        )
    }

    override fun getKeyboardStates(): Map<Char, TileState> {
        val keyStates = mutableMapOf<Char, TileState>()
        for (row in _guesses) {
            for (tile in row) {
                val current = keyStates[tile.letter]
                if (tile.state.priority() > (current?.priority() ?: -1)) {
                    keyStates[tile.letter] = tile.state
                }
            }
        }
        return keyStates
    }

    override fun generateShareText(puzzleNumber: Int?): String {
        val headerPrefix = if (puzzleNumber != null) "HMMMM — $displayName #$puzzleNumber" else "HMMMM — $displayName"
        val score = when(_status) {
            GameStatus.WON -> "${_guesses.size}/$maxAttempts"
            GameStatus.LOST -> "X/$maxAttempts"
            GameStatus.IN_PROGRESS -> "?/$maxAttempts"
        }

        val grid = _guesses.joinToString("\n") { row ->
            row.joinToString("") { tile ->
                when (tile.state) {
                    TileState.CORRECT -> "🟩"
                    TileState.PRESENT -> "🟨"
                    TileState.ABSENT -> "⬛"
                    else -> "⬜"
                }
            }
        }

        return "$headerPrefix $score\n\n$grid".trim()
    }
    private fun TileState.priority(): Int = when (this) {
        TileState.CORRECT -> 3
        TileState.PRESENT -> 2
        TileState.ABSENT -> 1
        TileState.PENDING -> 0
        TileState.EMPTY -> -1
    }
}