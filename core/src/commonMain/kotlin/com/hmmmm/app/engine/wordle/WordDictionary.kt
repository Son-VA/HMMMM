package com.hmmmm.app.engine.wordle

interface WordDictionary {
    val wordLength: Int
    val totalAnswersCount: Int
    val totalValidGuessesCount: Int

    fun isValidWord(word: String): Boolean
    fun getTargetWordForSeed(seed: Long): String
    fun getRandomTargetWord(): String
}

/**
 * Full official Wordle dictionary backed by compile-time generated chunks
 * from `core/dictionary/wordle/answers.txt` and `allowed_guesses.txt`.
 */
object FullWordleDictionary : WordDictionary {
    override val wordLength: Int = 5

    private val answers: List<String> by lazy {
        GeneratedWordleData.ANSWER_CHUNKS
            .flatMap { it.split(',') }
            .filter {it.length == wordLength}
    }

    private val validWords: Set<String> by lazy {
        buildSet ( answers.size + 11000 ) {
            addAll(answers)
            for (chunk in GeneratedWordleData.EXTRA_GUESS_CHUNKS) {
                for (word in chunk.split(',')) {
                    if (word.length == wordLength) add(word)
                }
            }
        }
    }

    override val totalAnswersCount: Int
        get() = answers.size

    override val totalValidGuessesCount: Int
        get() = validWords.size

    override fun isValidWord(word: String): Boolean {
        val normalized = word.trim().uppercase()
        return normalized.length == wordLength && normalized in validWords
    }

    override fun getTargetWordForSeed(seed: Long): String {
        val index = ((seed % answers.size) + answers.size).toInt() % answers.size
        return answers[index]
    }

    override fun getRandomTargetWord(): String {
        return answers.random()
    }
}

/**
 * Custom in-memory dictionary useful for deterministic unit tests or custom word packs.
 */
class InMemoryWordDictionary(
    override val wordLength: Int = 5,
    customTargets: List<String>,
    extraValidGuesses: Set<String> = emptySet()
) : WordDictionary {

    private val targets: List<String> = customTargets
        .map { it.trim().uppercase() }
        .filter { it.length == wordLength && it.all { ch -> ch in 'A'..'Z' } }
        .distinct()

    private val validWords: Set<String> = (targets + extraValidGuesses
        .map { it.trim().uppercase() }
        .filter { it.length == wordLength && it.all { ch -> ch in 'A'..'Z' } })
        .toSet()

    init {
        require(targets.isNotEmpty()) {
            "Dictionary must contain at least one valid $wordLength-letter target word."
        }
    }

    override val totalAnswersCount: Int
        get() = targets.size

    override val totalValidGuessesCount: Int
        get() = validWords.size

    override fun isValidWord(word: String): Boolean {
        return word.trim().uppercase() in validWords
    }

    override fun getTargetWordForSeed(seed: Long): String {
        val index = ((seed % targets.size) + targets.size).toInt() % targets.size
        return targets[index]
    }

    override fun getRandomTargetWord(): String {
        return targets.random()
    }
}