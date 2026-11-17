package com.hmmmm.app.engine.wordle

import com.hmmmm.app.engine.EvaluatedTile
import com.hmmmm.app.engine.TileState

object WordleEvaluator {

    /**
     * Evaluates a [guess] against a [target] using the two-pass Wordle rule.
     */
    fun evaluation(guess: String, target: String): List<EvaluatedTile> {
        val g = guess.uppercase()
        val t = target.uppercase()
        require(g.length == t.length) {
            "Guess length (${g.length}) must match target length (${t.length})"
        }

        val length = t.length
        val states = Array(length) { TileState.ABSENT }
        val remainingCounts = IntArray(26)

        // Pass 1: Lock in CORRECT matches and count unmatched target letters
        for (i in 0 until length) {
            if (g[i] == t[i]) {
                states[i] = TileState.CORRECT
            } else {
                val charIdx = t[i] - 'A'
                if (charIdx in 0..25) {
                    remainingCounts[charIdx]++
                }
            }
        }

        // Pass 2: Mark PRESENT only while unmatched letter budget remains
        for (i in 0 until length) {
            if (states[i] == TileState.CORRECT) continue

            val charIdx = g[i] - 'A'
            if (charIdx in 0..25 && remainingCounts[charIdx] > 0) {
                states[i] = TileState.PRESENT
                remainingCounts[charIdx]--
            }
        }

        return List(length) { i -> EvaluatedTile(g[i], states[i])}
    }
}