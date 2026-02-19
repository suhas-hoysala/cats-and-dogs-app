package com.suhashoysala.game.core

data class GuessResult(val cats: Int, val dogs: Int)

object GameEngine {
    fun chooseSecret(wordList: List<String>): String {
        require(wordList.isNotEmpty())
        return wordList.random()
    }

    fun evaluate(secret: String, guess: String): GuessResult {
        val s = secret.uppercase().trim()
        val g = guess.uppercase().trim()
        val len = minOf(s.length, g.length)

        var cats = 0
        val secretCounts = mutableMapOf<Char, Int>()
        val guessCounts = mutableMapOf<Char, Int>()

        for (i in 0 until len) {
            if (s[i] == g[i]) cats++
            else {
                secretCounts[s[i]] = (secretCounts[s[i]] ?: 0) + 1
                guessCounts[g[i]] = (guessCounts[g[i]] ?: 0) + 1
            }
        }

        var dogs = 0
        for ((ch, gc) in guessCounts) {
            val sc = secretCounts[ch] ?: 0
            dogs += minOf(gc, sc)
        }

        return GuessResult(cats = cats, dogs = dogs)
    }
}
