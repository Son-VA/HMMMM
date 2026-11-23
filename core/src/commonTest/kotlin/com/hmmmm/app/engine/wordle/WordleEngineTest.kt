package com.hmmmm.app.engine.wordle

import com.hmmmm.app.engine.GameStatus
import com.hmmmm.app.engine.TileState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class WordleEngineTest {

    @Test
    fun fullDictionaryLoadsAndRecognizesHmmmm() {
        assertTrue(FullWordleDictionary.totalAnswersCount >= 2000, "Expected 2,315+ answers")
        assertTrue(FullWordleDictionary.totalValidGuessesCount >= 12000, "Expected 12,900+ valid guesses")
        assertTrue(FullWordleDictionary.isValidWord("CRANE"))
        assertTrue(FullWordleDictionary.isValidWord("hmmmm"))
        assertFalse(FullWordleDictionary.isValidWord("ZZZZZ"))
    }

    @Test
    fun duplicateLettersScoreAccurately() {
        // Target: ABIDE (1 E at index 4) | Guess: SPEED (E at index 2 and 3)
        // First E -> PRESENT, Second E -> ABSENT
        val tiles = WordleEvaluator.evaluate(guess = "SPEED", target = "ABIDE")
        assertEquals(
            listOf(
                TileState.ABSENT,  // S
                TileState.ABSENT,  // P
                TileState.PRESENT, // E (1st)
                TileState.ABSENT,  // E (2nd)
                TileState.PRESENT  // D
            ),
            tiles.map { it.state }
        )
    }

    @Test
    fun gameWinsAndUpgradesKeyboardPriority() {
        val engine = WordleGameEngine(initialTargetWord = "CRANE")
        assertNull(engine.getRevealedTargetWord())

        // Guess 1: C is PRESENT (wrong spot), A is PRESENT
        val r1 = engine.submitGuess("REACT")
        assertTrue(r1.isValidWord)
        assertEquals(GameStatus.IN_PROGRESS, r1.status)
        assertEquals(TileState.PRESENT, engine.getKeyboardStates()['C'])

        // Guess 2: Exact match upgrades C from PRESENT to CORRECT
        val r2 = engine.submitGuess("CRANE")
        assertTrue(r2.isValidWord)
        assertEquals(GameStatus.WON, r2.status)
        assertEquals(TileState.CORRECT, engine.getKeyboardStates()['C'])
        assertEquals("CRANE", engine.getRevealedTargetWord())
    }

    @Test
    fun gameLosesAfterMaxAttempts() {
        val engine = WordleGameEngine(maxAttempts = 2, initialTargetWord = "SLATE")

        engine.submitGuess("CRANE")
        assertEquals(GameStatus.IN_PROGRESS, engine.status)

        val finalResult = engine.submitGuess("BRICK")
        assertEquals(GameStatus.LOST, finalResult.status)
        assertEquals("SLATE", engine.getRevealedTargetWord())
    }
}