package com.suhashoysala.game.state

import com.suhashoysala.game.dict.Dictionary
import com.suhashoysala.game.model.Guess
import kotlin.random.Random

object GameState {
    private var initialized: Boolean = false
    private var mode: String? = null
    private var secretWord: String = "word"
    private val guesses: MutableList<Guess> = mutableListOf()
    private val previouslyPlayedGames: MutableList<String> = mutableListOf()

    fun initialize(modeName: String, providedSecretWord: String?) {
        if (initialized) {
            if (this.mode != modeName) throw IllegalStateException("GameState already initialized with a different mode")
            return
        }
        this.mode = modeName
        if (modeName == "PROMPT") {
            if (providedSecretWord == null || providedSecretWord.isBlank()) throw IllegalArgumentException("Prompt mode requires a provided secret word")
            this.secretWord = providedSecretWord.lowercase()
        } else {
            val words = Dictionary.getFourLetterWords().toList()
            this.secretWord = if (words.isEmpty()) "word" else words[Random.nextInt(words.size)]
        }
        initialized = true
    }

    fun getSecretWord(): String {
        ensureInit()
        return secretWord
    }

    fun getMode(): String? {
        ensureInit()
        return mode
    }

    fun recordGuess(g: Guess) {
        ensureInit()
        guesses.add(g)
    }

    fun getGuesses(): List<Guess> {
        ensureInit()
        return guesses.toList()
    }

    fun addPreviouslyPlayedGame(id: String) {
        previouslyPlayedGames.add(id)
    }

    fun getPreviouslyPlayedGames(): List<String> = previouslyPlayedGames.toList()

    fun clear() {
        initialized = false
        mode = null
        secretWord = "word"
        guesses.clear()
    }

    private fun ensureInit() {
        if (!initialized) throw IllegalStateException("GameState is not initialized")
    }
}
