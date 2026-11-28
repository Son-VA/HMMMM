package com.hmmmm.app.wordle

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.hmmmm.app.HmmmmStorage
import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.engine.TileState
import com.hmmmm.app.engine.wordle.WordleGameEngine

class WordleController(
    private val engine: WordleGameEngine = WordleGameEngine()
) {
    val wordLength: Int = engine.wordLength
    val maxAttempts: Int = engine.maxAttempts

    var submittedGuesses by mutableStateOf<List<List<EvaluatedTile>>>(emptyList())
        private set

    var currentInput by mutableStateOf("")
        private set

    var keyboardStates by mutableStateOf<Map<Char, TileState>>(emptyMap())
        private set

    var gameStatus by mutableStateOf(GameStatus.IN_PROGRESS)
        private set

    var revealedTarget by mutableStateOf<String?>(null)
        private set

    var message by mutableStateOf<String?>(null)
        private set

    var shareText by mutableStateOf<String?>(null)
        private set

    var hardMode by mutableStateOf(engine.hardMode)
        private set

    init {
        restoreFromStorage()
    }

    fun reloadPersistedSession() {
        restoreFromStorage()
        currentInput = ""
        message = null
        shareText = null
    }

    private fun saveToStorage() {
        val guessesJoined = engine.guesses.joinToString(",") { row ->
            row.map { it.letter }.joinToString("")
        }
        HmmmmStorage.putString("wordle.target", engine.exportTargetWord())
        HmmmmStorage.putString("wordle.guesses", guessesJoined)
        HmmmmStorage.putString("wordle.hardMode", engine.hardMode.toString())
    }

    private fun restoreFromStorage() {
        val savedTarget = HmmmmStorage.getString("wordle.target") ?: return
        val savedHardMode = HmmmmStorage.getString("wordle.hardMode")?.toBooleanStrictOrNull() ?: false
        val savedGuesses = HmmmmStorage.getString("wordle.guesses")
            ?.split(',')
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        engine.restoreSession(
            savedTargetWord = savedTarget,
            savedGuesses = savedGuesses,
            savedHardMode = savedHardMode,
        )
        submittedGuesses = engine.guesses
        keyboardStates = engine.getKeyboardStates()
        gameStatus = engine.status
        revealedTarget = engine.getRevealedTargetWord()
        hardMode = engine.hardMode
    }

    fun onLetterClick(letter: Char) {
        if (gameStatus != GameStatus.IN_PROGRESS) return
        val upper = letter.uppercaseChar()
        if (upper !in 'A'..'Z') return
        if (currentInput.length < wordLength) {
            currentInput += upper
            message = null
        }
    }

    fun onBackspaceClick() {
        if (gameStatus != GameStatus.IN_PROGRESS) return
        if (currentInput.isNotEmpty()) {
            currentInput = currentInput.dropLast(1)
            message = null
        }
    }

    fun onEnterClick() {
        if (gameStatus != GameStatus.IN_PROGRESS) return
        val result = engine.submitGuess(currentInput)
        if (!result.isValidWord) {
            message = result.errorMessage
            return
        }

        currentInput = ""
        message = null
        syncFromEngine()

        if (gameStatus == GameStatus.WON) {
            message = when (submittedGuesses.size) {
                1 -> "Genius!"
                2 -> "Magnificent!"
                3 -> "Impressive!"
                4 -> "Splendid!"
                5 -> "Great!"
                else -> "Phew!"
            }
        } else if (gameStatus == GameStatus.LOST) {
            message = "Answer: $revealedTarget"
        }
    }

    fun onNewGameClick() {
        engine.startRandomGame()
        currentInput = ""
        message = null
        shareText = null
        syncFromEngine()
    }

    fun onShareClick() {
        shareText = engine.generateShareText()
    }

    fun dismissShareText() {
        shareText = null
    }

    fun onToggleHardMode(enabled: Boolean) {
        if (engine.setHardMode(enabled)) {
            hardMode = engine.hardMode
            message = if (enabled) "Hard Mode enabled" else "Hard Mode disabled"
        } else {
            message = "Hard Mode can only be enabled at the start of a round"
        }
    }

    private fun syncFromEngine() {
        submittedGuesses = engine.guesses
        keyboardStates = engine.getKeyboardStates()
        gameStatus = engine.status
        revealedTarget = engine.getRevealedTargetWord()
        hardMode = engine.hardMode
        saveToStorage()
    }
}