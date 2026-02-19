package com.suhashoysala.game.model

import com.suhashoysala.game.dict.Dictionary
import com.suhashoysala.game.state.GameState

data class Guess(
    val secretWord: String,
    val guess: String,
    val cats: Int?,
    val dogs: Int?,
    val guessNumber: Int
)

object GuessFactory {
    fun createAndRegister(guessInput: String, lastGuess: Guess?): Guess {
        val secret = GameState.getSecretWord()
        val guess = guessInput.lowercase().trim()

        val dict = Dictionary.getFourLetterWords()
        if (dict.isNotEmpty()) {
            if (guess.length != secret.length) throw IllegalArgumentException("Guess must be ${secret.length} letters")
            if (!dict.contains(guess)) throw IllegalArgumentException("Guess must be a valid word")
        }

        var catsCount = 0
        var dogsCount = 0
        val matchedSecret = BooleanArray(secret.length)
        val matchedGuess = BooleanArray(guess.length)

        val len = minOf(secret.length, guess.length)
        for (i in 0 until len) {
            if (secret[i] == guess[i]) {
                catsCount++
                matchedSecret[i] = true
                matchedGuess[i] = true
            }
        }

        val unmatchedSecretChars = mutableMapOf<Char, Int>()
        for (i in secret.indices) {
            if (!matchedSecret[i]) {
                val c = secret[i]
                unmatchedSecretChars[c] = (unmatchedSecretChars[c] ?: 0) + 1
            }
        }

        for (i in guess.indices) {
            if (!matchedGuess[i]) {
                val c = guess[i]
                val count = unmatchedSecretChars[c] ?: 0
                if (count > 0) {
                    dogsCount++
                    unmatchedSecretChars[c] = count - 1
                }
            }
        }

        val guessNumber = if (lastGuess == null) 1 else lastGuess.guessNumber + 1

        val g = Guess(secret, guess, catsCount, dogsCount, guessNumber)
        GameState.recordGuess(g)
        return g
    }

    fun errorGuess(guessInput: String, lastGuess: Guess, errorMessage: String): Guess {
        val secret = GameState.getSecretWord()
        val guess = guessInput.lowercase().trim()
        return Guess(secret, guess, null, null, lastGuess.guessNumber)
    }
}
