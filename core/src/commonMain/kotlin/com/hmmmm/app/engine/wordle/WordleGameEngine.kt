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

    var hardMode: Boolean = false
        private set

    fun setHardMode(enabled: Boolean): Boolean {
        // Allow toggling freely before any guesses are submitted, or turning off anytime
        if (!enabled || guesses.isEmpty()) {
            hardMode = enabled
            return true
        }
        return false
    }

    private fun validateHardMode(upperGuess: String): String? {
        if (!hardMode || guesses.isEmpty()) return null

        val lastRow = guesses.last()
        // 1. Every CORRECT letter must stay in the exact same position
        for (index in lastRow.indices) {
            val evaluated = lastRow[index]
            if (evaluated.state == TileState.CORRECT && upperGuess[index] != evaluated.letter) {
                val position = index + 1
                return "${position}${ordinalSuffix(position)} letter must be ${evaluated.letter}"
            }
        }

        // 2. Every PRESENT (and CORRECT) letter count from the previous guess must be included
        val requiredCounts = mutableMapOf<Char, Int>()
        for (evaluated in lastRow) {
            if (evaluated.state == TileState.CORRECT || evaluated.state == TileState.PRESENT) {
                requiredCounts[evaluated.letter] = (requiredCounts[evaluated.letter] ?: 0) + 1
            }
        }

        val missing = mutableListOf<String>()
        for ((letter, minCount) in requiredCounts) {
            val actualCount = upperGuess.count { it == letter }
            if (actualCount < minCount) {
                missing += if (minCount > 1) "$minCount ${letter}s" else "$letter"
            }
        }
        if (missing.isNotEmpty()) {
            return "Guess must contain ${missing.joinToString(", ")}"
        }

        return null
    }

    private fun ordinalSuffix(n: Int): String = when {
        n % 100 in 11..13 -> "th"
        n % 10 == 1 -> "st"
        n % 10 == 2 -> "nd"
        n % 10 == 3 -> "rd"
        else -> "th"
    }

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

    fun exportTargetWord(): String = targetWord

    fun restoreSession(
        savedTargetWord: String,
        savedGuesses: List<String>,
        savedHardMode: Boolean,
    ) {
        val normalizedTarget = savedTargetWord.trim().uppercase()
        if (normalizedTarget.length != wordLength || !normalizedTarget.all { it in 'A'..'Z' }) return

        this.targetWord = normalizedTarget
        this._guesses.clear()
        this._status = GameStatus.IN_PROGRESS
        this.hardMode = false

        for (rawGuess in savedGuesses) {
            val g = rawGuess.trim().uppercase()
            if (g.length == wordLength && g.all { it in 'A'..'Z' } && _status == GameStatus.IN_PROGRESS) {
                val evaluatedRow = WordleEvaluator.evaluate(g, targetWord)
                _guesses.add(evaluatedRow)
                _status = when {
                    g == targetWord -> GameStatus.WON
                    _guesses.size >= maxAttempts -> GameStatus.LOST
                    else -> GameStatus.IN_PROGRESS
                }
            }
        }
        this.hardMode = savedHardMode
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
                errorMessage = "Letters only!",
                status = _status
            )
        }

        if (!dictionary.isValidWord(normalized)) {
            return GuessResult(
                isValidWord = false,
                errorMessage = "Not in the word list!",
                status = _status
            )
        }

        val hardModeError = validateHardMode(normalized)
        if (hardModeError != null) {
            return GuessResult(
                isValidWord = false,
                errorMessage = hardModeError,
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
        val hardModeFlag = if (hardMode) "*" else ""
        val score = when (_status) {
            GameStatus.WON -> "${_guesses.size}/$maxAttempts$hardModeFlag"
            GameStatus.LOST -> "X/$maxAttempts$hardModeFlag"
            GameStatus.IN_PROGRESS -> "?/$maxAttempts$hardModeFlag"
        }

        val grid = _guesses.joinToString("\n") { row ->
            row.joinToString("") { tile ->
                when (tile.state) {
                    TileState.CORRECT -> "\uD83D\uDFE9"
                    TileState.PRESENT -> "\uD83D\uDFE8"
                    TileState.ABSENT -> "\u2B1B"
                    else -> "\u2B1C"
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